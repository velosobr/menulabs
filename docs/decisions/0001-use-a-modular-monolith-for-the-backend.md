---
status: "accepted"
date: 2026-12-24
deciders: Lino Veloso
---

# Use a modular monolith for the backend

## Context and Problem Statement

MenuLabs needs a multi-store backend covering accounts, stores, menus, orders, payments, notifications and metrics. It is built and operated by one engineer working with AI agents. How should the backend be structured so that business areas stay separate without the operational cost of a distributed system?

## Decision Drivers

- One person builds, reviews and operates the system.
- The free plan has to stay cheap to run.
- No order confirmed to a customer may be lost (NF-03).
- Data must be isolated between stores, with a second barrier in the database (SEG-01, SEG-02).
- The whole project must run locally with one command (NF-08).

## Considered Options

- Modular monolith with Spring Boot, Kotlin and PostgreSQL
- Microservices, one per business area

## Decision Outcome

Chosen option: "Modular monolith with Spring Boot, Kotlin and PostgreSQL", because it keeps business areas separate in code while leaving a single backend application and database to run, test and back up.

Business modules do not depend on each other. When one needs data from another synchronously, it uses an interface declared in `:common` and implemented by the module that owns the data. The first case is the order module reading menu prices to calculate totals on the server (PED-02).

### Consequences

- Good, because there is one backend application to run, monitor and restore.
- Good, because row level security can be applied in one database.
- Good, because orders always use current menu prices, with no copy to keep in sync.
- Bad, because modules cannot be scaled or deployed independently.
- Bad, because boundaries depend on discipline and automated checks, not on the network.
- Bad, because interfaces in `:common` can grow into hidden coupling if they are not kept small.

### Confirmation

- The Gradle build has no dependency between business modules.
- Code review rejects any module reading another module's tables.
- Every new interface in `:common` is justified in its pull request.

## Pros and Cons of the Options

### Modular monolith with Spring Boot, Kotlin and PostgreSQL

- Good, because local setup and end-to-end tests stay simple.
- Good, because a module can be extracted later if there is a real need.
- Bad, because a failure in one module can affect the whole backend.

### Microservices, one per business area

- Good, because each service can be deployed and scaled on its own.
- Bad, because it multiplies infrastructure, observability and failure handling for one person.
- Bad, because creating an order would depend on calls between services.

## More Information

- Requirements: `PRD.md`, sections 8 and 10.
- Related: [0002](0002-put-a-single-bff-in-front-of-the-backend.md).
- Revisit if one module needs to scale or be released separately from the others.
