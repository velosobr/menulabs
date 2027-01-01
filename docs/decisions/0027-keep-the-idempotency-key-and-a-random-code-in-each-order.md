---
status: "accepted"
date: 2027-01-01
deciders: Lino Veloso
---

# Keep the idempotency key and a random code in each order

## Context and Problem Statement

Customers order from phones that lose the connection, and tap again when nothing happens (PED-04). They have no account, so they follow the order with a link (PED-05). Every order is isolated by store ([ADR 8](0008-isolate-stores-with-row-level-security.md)), but the link does not say which store it is. How does the server recognize a repeated request, and how does it find an order from its link?

## Decision Drivers

- Repeating a request never creates a second order, also when both arrive together.
- A customer whose order was saved never sees it refused.
- Whoever does not have the link finds nothing, and the link shows nothing about the customer.
- One person operates the system. No new service and no cleaning job.

## Considered Options

- The key and the code are saved with the order
- Keys in their own table, removed after some time
- Keys in the memory of the BFF or in Redis

## Decision Outcome

Chosen option: "The key and the code are saved with the order", because both live exactly as long as the order, in the same transaction.

**Repeated requests**

- **Key.** Unique in each store. The same key in another store is another order.
- **Content.** The order keeps the SHA-256 of the request. The same key with another content gets 422, with `IDEMPOTENCY_KEY_REUSED`.
- **Order of the checks.** The key comes before every rule. A store that closed after the first request still returns the saved order, as it is now.
- **Refused orders** save nothing, so they do not use the key.
- **Two at once.** The second one waits for a lock of PostgreSQL, made of the store and the key, and returns the order of the first. After 3 seconds it gets 409, with `REQUEST_IN_PROGRESS`. The BFF waits for 5.

**Link of the customer**

- **Code.** 16 random bytes, written with 22 characters. It is not the ID of the order, which the dashboard and other routes show.
- **From the code to the store.** A table without a policy has the SHA-256 of each code and its store. Reading the whole table opens no order.
- **What it shows.** The status, the items, the amounts and the payment. Never the name, the phone, the address or the notes of the items, because people forward links.

### Consequences

- Good, because a retry works days later, and after a restart.
- Good, because there is nothing to clean.
- Good, because a double tap shows the order, and not an error.
- Bad, because requests that wait for the same key hold a connection to the database, for up to 3 seconds.
- Bad, because the hash of the request comes from the name and the phone, so erasing a customer must also erase it.
- Bad, because a release that changes a field of the request refuses the retries that started before it.
- Bad, because a lost link cannot be recovered by the customer. The store can send it again.

### Confirmation

- Tests send the same order many times, one after the other and at the same time, and count the orders and their numbers.
- A test holds the first request, and expects the 409.
- `StoreIsolationTest` attacks the orders, and a test reads the table of codes and opens nothing with it.
- A test compares the public answer with everything that the customer typed.

## Pros and Cons of the Options

### Keys in their own table, removed after some time

- Good, because the order has no technical columns.
- Bad, because it needs a job that visits every store.
- Bad, because a retry after that time creates a second order.

### Keys in the memory of the BFF or in Redis

- Good, because it refuses before reaching the backend.
- Bad, because a restart forgets the keys, which is when customers try again.
- Bad, because the key and the order are not saved together.

## More Information

- Requirements: PED-04 and PED-05 in `PRD.md`.
- Related: [0006](0006-write-the-client-api-contract-first-and-only-add-to-it.md), [0008](0008-isolate-stores-with-row-level-security.md), [0020](0020-count-requests-in-the-memory-of-the-bff.md).
- `be-privacy` erases the hash with the customer. `site-tracking` decides for how long the page shows an order.
