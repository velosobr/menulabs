---
status: "accepted"
date: 2026-12-30
deciders: Lino Veloso
---

# Send order changes with server-sent events and recover them with a cursor

## Context and Problem Statement

A new order must reach the open dashboard in up to 5 seconds (NF-02), and no confirmed order can be lost (NF-03). Phones lose the connection all the time. Which channel carries the changes, and how does a client get what it missed?

## Decision Drivers

- The simplest option that meets NF-02 and recovers from a lost connection.
- A lost connection may delay an order, but never hide it.
- The same path works in the browser, on Android and on the desktop, through the BFF.
- One person operates the system, with one instance of the backend and no message broker.

## Considered Options

- Server-sent events (SSE), with a cursor
- WebSocket
- Periodic requests

## Decision Outcome

Chosen option: "Server-sent events, with a cursor", because the changes only go from the server to the client, it is plain HTTP, and resuming from the last event is part of the standard.

- **One way to recover.** Each change has a cursor, sent as the event ID. The client comes back with the last one, in `Last-Event-ID` or `after`, and receives everything since then. The first cursor comes with the queue.
- **The database is the source.** Each stream reads the changes after its cursor from the database. The signal sent after the commit only makes it read sooner. It also reads every 3 seconds, which covers a lost signal and a second instance.
- **Cursors follow the commits.** The change is saved in the transaction of the order, with a number from a counter of the store. The counter stays locked until the commit. A common sequence could show change 11 before 10, and the client would never see 10.
- **A cursor that may hide a change is refused.** The numbers have no gaps, so a missing change is noticed. The answer is 410 with `CURSOR_EXPIRED`, and the client loads the queue again.
- **At least once.** The same change may arrive twice. The client keeps the order with the highest `version`.
- **Changes point to orders.** They hold no personal data, and the content is read when it is sent.
- **Periodic requests stay available.** `order-changes` uses the same cursor, for networks that cut long connections.
- **Closed app.** Push notifications are another channel, decided in `be-push`. It can follow the same changes with its own cursor.

### Consequences

- Good, because a failure between the commit and the delivery loses nothing.
- Good, because the live channel and the recovery run the same query.
- Good, because there is no broker, and proxies need no special support.
- Bad, because orders of the same store are saved one at a time, for a few milliseconds each.
- Bad, because each open stream makes one short query every 3 seconds.
- Bad, because the native `EventSource` of the browser cannot send headers, which matters for authentication without cookies.
- Bad, because a database restored from a backup can reuse the numbers of old cursors. `backup` decides how to refuse them.

### Confirmation

- `OrderStreamTest` covers arrival, reconnection, simultaneous orders with a connection that drops, an undone order, a lost signal and another store.
- `OrderFeedTest` covers pages, refused cursors and an order that is still being saved.
- `OrderStreamShutdownTest` checks that open streams do not delay the shutdown.
- `bff-order-slice` measures the time until the client.

## Pros and Cons of the Options

### WebSocket

- Good, because it also carries messages from the client.
- Bad, because nothing here needs that, and commands already have HTTP operations.
- Bad, because reconnection and recovery are written by hand in each client, and the BFF would relay another protocol.

### Periodic requests

- Good, because it is the simplest, and has no open connections.
- Bad, because the interval adds to the delay, and an idle queue keeps using the network and the battery of the phone.

## More Information

- Requirements: NF-02, NF-03 and PAI-01 in `PRD.md`. This is ADR 5 of its section 10.2.
- Related: [0002](0002-put-a-single-bff-in-front-of-the-backend.md), [0006](0006-write-the-client-api-contract-first-and-only-add-to-it.md), [0008](0008-isolate-stores-with-row-level-security.md).
- Revisit with several instances and hundreds of open dashboards. PostgreSQL `LISTEN/NOTIFY` can then replace the signal without changing the clients.
