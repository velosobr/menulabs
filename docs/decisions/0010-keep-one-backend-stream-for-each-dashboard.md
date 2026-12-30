---
status: "accepted"
date: 2026-12-30
deciders: Lino Veloso
---

# Keep one backend stream for each dashboard

## Context and Problem Statement

The backend sends order changes with server-sent events, and a client comes back with its last cursor ([0009](0009-send-order-changes-with-server-sent-events.md)). The dashboards only reach the backend through the BFF ([0002](0002-put-a-single-bff-in-front-of-the-backend.md)). Now two connections can drop instead of one. How does the BFF connect an open dashboard to the backend?

## Decision Drivers

- A lost connection, on either side of the BFF, may delay an order but never hide it (NF-03).
- An order reaches the dashboard in up to 5 seconds (NF-02).
- The BFF has no business rules and no database.
- A store has few dashboards open at the same time.

## Considered Options

- One backend stream for each dashboard
- One backend stream for each store, shared by its dashboards
- One backend stream for every store

## Decision Outcome

Chosen option: "One backend stream for each dashboard", because the cursor of the dashboard goes straight to the backend, and the BFF keeps nothing that a failure could lose.

- **One way to recover.** When the backend drops the connection, the BFF ends the stream of the dashboard. The dashboard comes back with its last cursor, exactly as when it loses the BFF.
- **Errors arrive before the stream.** The BFF only opens the stream of the dashboard after the backend accepts the cursor. A 410 or a 503 is a normal HTTP answer.
- **Silence is a failure.** The backend sends a sign of life every 3 seconds. After 10 seconds without anything, the BFF ends the stream. It forwards each sign of life, which also reveals a dashboard that left.
- **Nothing is skipped.** A change that the BFF cannot read ends the stream, and the cursor of the dashboard does not advance.

### Consequences

- Good, because the BFF has no recovery rules, no history and no list of who received what.
- Good, because a slow dashboard only delays itself.
- Good, because `be-auth` can check each dashboard in the backend.
- Bad, because each dashboard costs one connection and one short query every 3 seconds in the backend.
- Bad, because a restart of the backend makes every dashboard come back at once.
- Bad, because a change that the BFF can never read keeps the dashboard reconnecting. The log shows it, and the queue has the same problem, so nobody works without knowing.

### Confirmation

- `OrderStreamTest`, in the BFF, covers both connections dropping, a silent backend, a backend that is down, an unreadable change, another store and a dashboard that leaves.
- `LocalEnvironmentTest` runs in CI against the real backend and fails when an order takes more than 5 seconds.

## Pros and Cons of the Options

### One backend stream for each store, shared by its dashboards

- Good, because the backend has one connection for each store with an open dashboard.
- Bad, because each dashboard comes back at a different point, so the BFF must join what was missed with what is new, without a gap.
- Bad, because a slow dashboard needs its own queue, with a rule for when it is full.
- Bad, because the BFF would have to check who may follow the store.

### One backend stream for every store

- Good, because it has the fewest connections.
- Bad, because it has the problems of the shared stream.
- Bad, because it crosses the isolation between stores ([0008](0008-isolate-stores-with-row-level-security.md)).

## More Information

- Requirements: NF-02 and NF-03 in `PRD.md`.
- Revisit with hundreds of open dashboards. The clients would not change.
