---
status: "accepted"
date: 2027-01-02
deciders: Lino Veloso
---

# Read the store and the menu again every minute

## Context and Problem Statement

The dashboard app shows whether the store is open, paused or closed (LOJ-03) and what is sold out (CAR-03). Both change without the app: another device pauses the store, the web edits the menu, and the opening hours end. The live channel only carries orders ([0009](0009-send-order-changes-with-server-sent-events.md)). How does the screen keep up?

## Decision Drivers

- The app never says that a store is open after it closed by the hours.
- The rules of the opening hours live only in the backend.
- A late answer never undoes a change that the server confirmed.

## Considered Options

- Read again every minute, while it is on screen
- Calculate the opening hours in the app
- Send the store and the menu through the live channel
- Read only when the screen opens

## Decision Outcome

Chosen option: "Read again every minute, while it is on screen", because it covers every cause of a change with one rule, and no change to the contract.

- **The store** is read while the store is on screen. **The menu** is read only while its tab is open.
- **Also at once** when the screen opens and when the connection comes back.
- **A change has priority.** A reading that started before a change, and ends after it, is thrown away.
- **The server decides.** An order sent to a closed store is refused whatever the app shows.

### Consequences

- Good, because a change made elsewhere appears without anyone touching the screen.
- Good, because the app has no copy of the rules of time zones and of clocks that change.
- Bad, because the screen can be one minute late.
- Bad, because each open app makes one or two small requests a minute, even when nothing changed.

### Confirmation

- Tests with a virtual clock close the store while the app is open, and deliver an old reading after a change.

## Pros and Cons of the Options

### Calculate the opening hours in the app

- Good, because the change appears on the second.
- Bad, because it does not see a pause or an edit, and repeats rules that already have exceptions for the clock.

### Send the store and the menu through the live channel

- Good, because every change appears at once.
- Bad, because the contract, the BFF and the backend change, for a delay that loses no order.

### Read only when the screen opens

- Good, because it makes the fewest requests.
- Bad, because the app stays open all day on the counter, and would say "open" all night.

## More Information

- Requirements: CAR-03 and LOJ-03 in `PRD.md`.
- Related: [0009](0009-send-order-changes-with-server-sent-events.md), [0014](0014-follow-orders-in-the-app-only-while-it-is-visible.md), [0029](0029-ask-the-server-before-saying-that-a-change-failed.md).
- Revisit if the live channel starts to carry more than orders, or if the requests weigh on the BFF.
