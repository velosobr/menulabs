---
status: "accepted"
date: 2026-12-31
deciders: Lino Veloso
---

# Give each setting of a store its own version

## Context and Problem Statement

A store has opening hours, a manual pause, and delivery with fees, pickup and an address (LOJ-03 and LOJ-04). They are edited on different screens, often by different people, while customers order. The answer of the API is always the whole store. How are the settings saved so that nobody erases the work of someone else, a pause always works, and an order never sees half of an edit?

## Decision Drivers

- Pausing takes one tap, and must work when the store is overloaded.
- An edit over an old screen must not erase a newer one.
- An order must read hours, fees and minimum from the same moment.
- Hours past midnight and changes of the clock must not open or close a store by surprise.

## Considered Options

- One version for each form, and none for the pause
- One version for all the settings
- No version, and the last edit wins

## Decision Outcome

Chosen option: "One version for each form, and none for the pause", because it refuses only the edits that would really erase something.

- **Versions.** Hours and delivery have one each, like the profile. An edit over an old one is refused with `EDIT_CONFLICT`.
- **Pause.** The request says the wanted state, so repeating it is harmless. It has no version, changes no other version and is never refused because of an edit.
- **Storage.** One row for each store, apart from the profile. Hours and delivery are `jsonb` documents, always saved and read whole. Each command writes only its own columns.
- **Neighborhoods.** The dashboard creates the ID, which is only unique inside the store. Orders keep their copy of the name and fee, so a neighborhood can be deleted.
- **Hours.** They are local times. For each day, the start and the end become instants in the time zone of the store, and the store is open between them. A time that does not exist on that day counts from the change of the clock. One that happens twice counts the first time.
- **Where the rule runs.** Only in the backend. Clients receive whether the store is open and when it opens.

### Consequences

- Good, because a pause never waits for a form, and never breaks one.
- Good, because an order takes its rules from one row, without a lock.
- Good, because no client needs a library of time zones.
- Bad, because the database does not check the content of the documents. Only validated settings are written.
- Bad, because two people who tap pause and resume together do not notice each other. The last one stays.
- Bad, because an order that arrives together with the pause can still enter.

### Confirmation

- The cases of `domain-examples/store-hours.json` and `store-hours-validation.json` run as tests, with others for the change of the clock.
- Tests pause a store in the middle of each edit, and save the same setting at the same time.
- `StoreIsolationTest` attacks the table, and a test uses the neighborhood of another store.

## Pros and Cons of the Options

### One version for all the settings

- Good, because there is a single number to send back.
- Bad, because a pause at the counter would refuse the edit of a fee in the office.

### No version, and the last edit wins

- Good, because nothing is ever refused.
- Bad, because an old screen would bring back old fees, and nobody would notice.

## More Information

- Requirements: LOJ-03 and LOJ-04 in `PRD.md`.
- Related: [0008](0008-isolate-stores-with-row-level-security.md), [0018](0018-keep-every-link-of-a-store.md), [0023](0023-keep-the-options-inside-each-product.md).
- Revisit if stores ask for holidays, or for a pause that ends by itself.
