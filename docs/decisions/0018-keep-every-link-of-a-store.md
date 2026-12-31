---
status: "accepted"
date: 2026-12-31
deciders: Lino Veloso
---

# Keep every link that a store has used

## Context and Problem Statement

Each store has a public link, such as `/brasa-27`, which it sends on WhatsApp and prints on a QR code (LOJ-02). Links are unique across the platform, while the database only shows one store at a time ([ADR 8](0008-isolate-stores-with-row-level-security.md)). Can a link change after customers have it, and how does a link become a store without opening the isolation?

## Decision Drivers

- A printed link must never open the store of someone else, who could receive the payments.
- A typing mistake or a new name must not trap the store.
- Two accounts can ask for the same link at the same moment.
- Nobody should be able to reserve many names.
- Only what is already public can be outside the isolation.

## Considered Options

- The link can change, and the store keeps the old ones
- The link never changes
- The link can change, and the old one is free after some time

## Decision Outcome

Chosen option: "The link can change, and the store keeps the old ones", because it is the only one that fixes a mistake without giving the customers of a store to another.

- **Table of links.** It has only the link and the store, and no isolation. The link is the primary key, so the database decides who gets it. Everything else about the store stays isolated, and is read after the store is known.
- **Old links.** They lead to the same store. The answer has the current link, and the storefront redirects when it is different. The redirect is temporary, because a store may return to an old link, and browsers keep a permanent one.
- **Limits.** A store has up to 5 links, including the old ones. An account owns up to 5 stores.
- **Reserved links.** The list is in `shared/`: the routes of the BFF, words the platform may need, and everything that starts with `menulabs`. The answer is the same as for a link in use.
- **Edits.** The profile has a version, and an edit says which one it changes. An old version is refused with `EDIT_CONFLICT`.

### Consequences

- Good, because a QR code works for as long as the store exists.
- Good, because simultaneous requests need no extra care in the code.
- Bad, because a link that a store abandoned is never free again.
- Bad, because the links of all stores can be read together by the application. They are public, but the list is not published.
- Bad, because a person with many accounts can still reserve names. The BFF limits registrations.

### Confirmation

- Tests ask for the same link at the same time, for a reserved link and for the old link of another store.
- `StoreTableRulesTest` lists the table of links as an exception, with the reason.
- A test of the BFF fails when a route is not in the reserved list.

## Pros and Cons of the Options

### The link never changes

- Good, because there is nothing to redirect.
- Bad, because the only way out of a mistake is another store, without the menu and the orders.

### The old link is free after some time

- Good, because good names return.
- Bad, because a printed QR code has no end date, and whoever takes the name receives the customers.

## More Information

- Requirements: LOJ-01 and LOJ-02 in `PRD.md`.
- Related: [0006](0006-write-the-client-api-contract-first-and-only-add-to-it.md), [0008](0008-isolate-stores-with-row-level-security.md), [0012](0012-sign-in-with-short-access-tokens-and-rotating-refresh-tokens.md).
- `bff-storefront` redirects the old links. `be-privacy` decides what happens to the links of a deleted store.
- Revisit if stores can be sold or transferred, or have their own domain.
