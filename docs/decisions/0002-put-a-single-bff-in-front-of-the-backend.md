---
status: "accepted"
date: 2026-12-24
deciders: Lino Veloso
---

# Put a single BFF in front of the backend

## Context and Problem Statement

Three clients use MenuLabs: the public storefront, the web dashboard and the dashboard app. The storefront is anonymous, while the dashboards require login, and each client needs data in a different shape. Where should client-specific concerns live?

## Decision Drivers

- Keep client-specific concerns out of the business modules.
- Give clients one entry point for sessions and rate limiting (SEG-05).
- Let screens be built in parallel against a contract with stubs.
- Keep the number of applications small enough for one person to operate.
- New orders must reach an open dashboard within 5 seconds (NF-02).

## Considered Options

- One separate BFF application for all clients
- BFF as a module inside the monolith
- One BFF for the storefront and another for the dashboards

## Decision Outcome

Chosen option: "One separate BFF application for all clients", because it separates client concerns from business rules and gives clients a single entry point, while adding only one application to operate.

The BFF is a Spring application with separate areas for the storefront and the dashboards. It has no business rules and no database of its own.

### Consequences

- Good, because the backend exposes one API and does not need to know about each client.
- Good, because sessions and rate limiting live in one place.
- Good, because client contracts can change without changing business modules.
- Bad, because there are two applications to deploy, monitor and keep compatible.
- Bad, because there is an internal contract to maintain and identity to forward.
- Bad, because every request and real-time event crosses an extra network hop.
- Bad, because public and authenticated traffic share the same application.

### Confirmation

- The order slice measures the time from order creation to arrival on the dashboard and compares it with NF-02.
- Contract tests run the BFF against the real backend.
- Code review rejects business rules or persistence in the BFF.

## Pros and Cons of the Options

### One separate BFF application for all clients

- Good, because it draws a clear line between client adaptation and business rules.
- Bad, because it costs more than a module for the same features.

### BFF as a module inside the monolith

- Good, because it is the cheapest option to build and operate.
- Good, because there is no extra hop, internal contract or identity forwarding.
- Bad, because the separation is only a convention inside one application.

### One BFF for the storefront and another for the dashboards

- Good, because public and authenticated traffic are isolated.
- Good, because each one can evolve on its own.
- Bad, because the foundation, deployment and monitoring are duplicated.

## More Information

- Related: [0001](0001-use-a-modular-monolith-for-the-backend.md), [0003](0003-build-the-dashboard-with-react-and-compose.md).
- How the storefront is rendered is a separate decision.
- Revisit if storefront traffic affects the dashboards, or if the extra hop prevents meeting NF-02.
