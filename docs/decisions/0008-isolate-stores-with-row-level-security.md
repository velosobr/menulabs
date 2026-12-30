---
status: "accepted"
date: 2026-12-30
deciders: Lino Veloso
---

# Isolate stores with row level security

## Context and Problem Statement

All stores share one PostgreSQL database. A query that forgets to filter by store would show customers and orders of another business. SEG-02 requires a second barrier in the database. How does the database know the current store, and how do we keep that barrier in every new table?

## Decision Drivers

- A forgotten filter must not leak data, in Hibernate, JDBC or native SQL.
- A forgotten store must fail, not return an empty list.
- A mistake in a migration must fail the build, not depend on review.
- One person operates the system, so there is one database and one application.

## Considered Options

- Row level security with the store defined in each transaction
- Filters added by Hibernate
- One schema or database per store

## Decision Outcome

Chosen option: "Row level security with the store defined in each transaction", because it covers every way of reaching the data with a few lines per table.

- **Store of the transaction.** `StoreTransactions.inStore(storeId) { }` opens the transaction and calls `set_config('menulabs.store_id', ..., true)`. The value ends with the transaction, so it never returns to the connection pool. A nested call must use the same store. No thread state is involved.
- **Tables.** Each one has `store_id uuid NOT NULL`, a primary key `(store_id, id)`, row level security enabled and forced, and the single policy `store_isolation`. Foreign keys and unique rules include `store_id`, because PostgreSQL checks them without the policy.
- **Database users.** `menulabs_owner` runs the migrations and owns the tables. `menulabs_app` only reads and writes rows, with grants written in each migration. Both are used by the same process, through separate connections. The application does not start with a user that can bypass the isolation, directly or by becoming another user.
- **Exceptions.** Tables that belong to no store are listed in the test, with the reason.
- **Work across stores.** Jobs and administrative operations list the stores and open one transaction for each. No user of the application bypasses the policies. A public address or tracking code is resolved to a store through a small table without a policy.
- **Hibernate.** It uses the same transaction, so the policies apply to its queries, but not to objects it already holds in memory. The module that brings it turns off `spring.jpa.open-in-view`, includes the store in the identifier of the entities and keeps store data out of the second-level cache.
- **Identifiers.** The application creates random UUIDs. Modules keep `store_id` without a foreign key to the table of stores, which belongs to the store module.

### Consequences

- Good, because native SQL and forgotten filters are covered.
- Good, because the rules do not depend on the choice between JDBC and Hibernate.
- Bad, because each transaction makes one more round trip to the database.
- Bad, because migrations that change existing rows must lift `FORCE` for a moment.
- Bad, because backups need a user that bypasses the policies.
- Bad, because it does not protect against everything. The database trusts the store it receives, so the application must check that the user may use it. SQL written by an attacker could also define another store.

### Confirmation

- `StoreTableRulesTest` reads the database catalog after the migrations and refuses any table, view, function or grant outside the rules.
- `StoreIsolationTest` attacks every table as another store. A table without sample rows fails.
- `DatabaseRoleCheckTest` covers the users that the application must refuse.
- `StoreTransactionsTest` covers the pool, nested transactions, rollback and virtual threads.

## Pros and Cons of the Options

### Filters added by Hibernate

- Good, because it needs no change in the database.
- Bad, because native SQL and JDBC are not covered, and it is not a second barrier.

### One schema or database per store

- Good, because the separation is the strongest.
- Bad, because every migration, connection pool and backup is multiplied by the number of stores.

## More Information

- Requirements: SEG-01 and SEG-02 in `PRD.md`. This is ADR 3 of its section 10.2.
- Related: [0001](0001-use-a-modular-monolith-for-the-backend.md).
- Revisit if one store needs its own database.
