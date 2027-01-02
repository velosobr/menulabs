---
status: "accepted"
date: 2027-01-01
deciders: Lino Veloso
---

# Record each change of an order with the account that made it

## Context and Problem Statement

The store accepts, rejects, moves and cancels orders from several devices (PED-06). Every change must say who made it, when and why. Two people may touch the same order at the same moment, and a phone may send the same change twice. How is a change decided, and what is kept about it?

## Decision Drivers

- The status, the record and the live channel never disagree.
- A repeated tap is not an error and does not leave a second record.
- As few copies of personal data as possible.
- The app asks the server after a conflict or a lost answer ([ADR 29](0029-ask-the-server-before-saying-that-a-change-failed.md)), so the answers must be clear.

## Considered Options

- Lock the order, apply the rule, and record the account
- Ask for the version that the person was seeing
- Record a copy of the name

## Decision Outcome

Chosen option: "Lock the order, apply the rule, and record the account", because the wanted status already says the intention, and the account already has the name.

**Deciding**

- **One at a time.** The transaction locks the row of the order, reads it again, and only then applies the rules of `shared/`. After 3 seconds the answer is 409, with `REQUEST_IN_PROGRESS`.
- **Already there.** Asking for the current status succeeds, and nothing is saved. The first reason stays.
- **Not possible anymore.** 409, with `ORDER_CONFLICT`. A missing reason is 422.
- **No way back.** Nothing is undone and nothing expires. A wrong step is cancelled, with a reason.

**Recording**

- **Together.** The status, the record and the line that feeds the live channel are saved in one transaction.
- **Account.** The record has the ID of the account, and the name is read when the order is shown. The database refuses a change of the store without an account.
- **Deleted account.** The record stays. The ID points to nobody, and the name is empty.
- **Only added.** The application cannot change or delete a record.
- **Written reason.** Only the members of the store read it. The customer sees the reason of the list.

### Consequences

- Good, because two devices that accept together both succeed, with one record.
- Good, because a corrected name appears in the old orders, and deleting an account needs nothing here.
- Good, because `be-payments` can use the same lock and record.
- Bad, because a person with an old screen can cancel an order that already moved.
- Bad, because showing orders reads two more tables.
- Bad, because the written reason may have personal data, which `be-privacy` has to erase.

### Confirmation

- `OrderStatusTest` walks through every transition, and `OrderStatusRaceTest` sends changes together.
- `OrderRecordTest` reads the record of new, manual and old orders, and of a deleted account.
- `StoreIsolationTest` attacks the record, and `PersonalDataLeakTest` looks for the written reason.

## Pros and Cons of the Options

### Ask for the version that the person was seeing

- Good, because nobody acts on an old screen.
- Bad, because two devices that accept together show an error for nothing.
- Bad, because every live update would refuse a tap that is on its way.

### Record a copy of the name

- Good, because the name stays after the account is deleted.
- Bad, because that is personal data that someone asked to delete, in one more place.

## More Information

- Requirements: PED-06 in `PRD.md`.
- Related: [0008](0008-isolate-stores-with-row-level-security.md), [0009](0009-send-order-changes-with-server-sent-events.md), [0027](0027-keep-the-idempotency-key-and-a-random-code-in-each-order.md), [0029](0029-ask-the-server-before-saying-that-a-change-failed.md).
- Revisit if stores ask to undo a step or to reject old orders automatically.
