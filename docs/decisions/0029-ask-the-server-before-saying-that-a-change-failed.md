---
status: "accepted"
date: 2027-01-01
deciders: Lino Veloso
---

# Ask the server before saying that a change failed

## Context and Problem Statement

The dashboard app accepts, rejects and moves orders (PED-06) and confirms payments (PAG-02). Several devices handle the same store, and phones lose answers all the time. What does the app show while a change is on its way, when another device was faster, and when the answer never arrives?

## Decision Drivers

- The kitchen starts cooking because of what the screen says.
- The app never states something that the server did not confirm.
- A double tap must not take two steps.

## Considered Options

- Wait for the server, and ask it when the answer is lost
- Show the new state at once, and undo it after a failure
- Keep the change and send it again until it works

## Decision Outcome

Chosen option: "Wait for the server, and ask it when the answer is lost", because it is the only one in which the screen is never ahead of the order.

- **The request says the wanted state.** Asking for the current one succeeds and changes nothing, so a person can always try again.
- **Two ways to finish.** The answer or the live channel, whichever comes first. The highest `version` stays.
- **Lost answer.** The app reads the order. It either has the new state, or the app says that the change did not work. When the order cannot be read either, the app says that it does not know.
- **Conflict (409).** The app reads the order, shows it, and says who changed it. It is never a success, unless the order is already in the wanted state.
- **One change at a time for each order,** and at least 1 second after one that worked. The next button appears in the same place, where the second tap of a double tap would land.
- **No connection, no changes.** The buttons are off while the app says that it is disconnected. Nothing waits to be sent later.

### Consequences

- Good, because two devices never show different states for long.
- Good, because the app never repeats a change by itself.
- Bad, because each tap waits for the network.
- Bad, because nobody can accept orders offline.

### Confirmation

- `OrderChangerTest` covers the answers, the conflict and the lost answer.
- `OrderActionsTest` covers double taps, the live channel and the connection that drops.

## Pros and Cons of the Options

### Show the new state at once, and undo it after a failure

- Good, because it feels instant.
- Bad, because someone may already be cooking an order that the customer sees as rejected.

### Keep the change and send it again until it works

- Good, because it survives a long drop.
- Bad, because an old decision reaches an order that another person already handled.

## More Information

- Requirements: PED-06 and PAG-02 in `PRD.md`.
- Related: [0009](0009-send-order-changes-with-server-sent-events.md), [0014](0014-follow-orders-in-the-app-only-while-it-is-visible.md), [0024](0024-ring-in-the-app-until-each-order-is-opened.md).
- Revisit if stores ask to work offline (PAI-06).
