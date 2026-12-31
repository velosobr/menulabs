---
status: "accepted"
date: 2026-12-31
deciders: Lino Veloso
---

# Keep the options inside each product

## Context and Problem Statement

A product can have sizes and groups of options, such as "Extras" with a minimum, a maximum and prices (CAR-02). The same group often appears in several products. Several people change the menu at the same time, from the counter and from the office, while customers order. Who owns a group, how is it stored, and what does an open editor protect?

## Decision Drivers

- An edit must never change a product that is not on the screen.
- An order must never see half of an edit.
- Marking something as sold out takes one tap, also when it is in many products (CAR-03).
- At most one product is featured in each category, also with simultaneous edits (CAR-09).

## Considered Options

- Each product has its own groups, stored with it as a document
- Each product has its own groups, in separate tables
- Groups belong to the store and are shared by products

## Decision Outcome

Chosen option: "Each product has its own groups, stored with it as a document", because an edit has a visible limit, and one row is always read whole.

- **Groups.** They live in `jsonb` columns of the product. The same group in two products is two copies. Copies may keep the same IDs, which are only unique inside a product, so a screen can put "Egg, in 2 products" together.
- **Sold out.** One call takes many products, sizes and options, and changes all or none. It does not change the version of a product, so it never blocks an open editor. An edit does not carry availability, and keeps what is saved.
- **Version.** It grows when something that the editor sends changes, including a highlight lost to another product. An edit over an old version is refused with `EDIT_CONFLICT`.
- **Order.** The screen sends the whole menu. If a category or product was created or deleted in the meantime, the answer is `EDIT_CONFLICT`.
- **Simultaneous changes.** The changes of one store wait for each other, and reading never waits. A unique index allows a single featured product in each category.
- **Deleted products.** The row is deleted. Orders keep their copy of the name and price.

### Consequences

- Good, because the price of an order comes from one query, without a lock.
- Good, because the shared rules receive the product as it is stored.
- Bad, because changing the price of an option in many products takes many edits.
- Bad, because the database does not check the content of the document. Only validated products are written.
- Bad, because two screens that reorder the same products do not notice each other. The last one stays.

### Confirmation

- Tests edit, feature, reorder and sell out the same menu at the same time.
- `StoreIsolationTest` attacks the tables, and tests use the photo, the category and the product of another store.
- Tests order with an old price and with something sold out.

## Pros and Cons of the Options

### Each product has its own groups, in separate tables

- Good, because the database checks every field and reference.
- Bad, because a product comes from several queries, and an edit between them would mix two versions.

### Groups belong to the store and are shared by products

- Good, because one edit changes the price everywhere.
- Bad, because that edit changes products the person is not looking at.
- Bad, because each product would need exceptions for its own limits and prices.

## More Information

- Requirements: CAR-01, CAR-02, CAR-03 and CAR-09 in `PRD.md`.
- Related: [0001](0001-use-a-modular-monolith-for-the-backend.md), [0006](0006-write-the-client-api-contract-first-and-only-add-to-it.md), [0008](0008-isolate-stores-with-row-level-security.md), [0015](0015-redraw-every-image-and-serve-it-by-its-own-id.md).
- Revisit if stores with many products ask to change an option everywhere at once.
