---
status: "accepted"
date: 2026-12-26
deciders: Lino Veloso
---

# Write the client API contract first and only add to it

## Context and Problem Statement

The storefront, the web dashboard and the dashboard app talk to one BFF. Their screens are built in parallel with the backend, before the endpoints exist. The storefront and the web dashboard are published together with the BFF, but an installed app may stay on an old version for months. How is the API described, and how can it change without breaking an app that is already installed?

## Decision Drivers

- Screens must be built against realistic examples before the backend exists.
- An app that was not updated must keep receiving and handling orders.
- A break must be found by CI, not by a store owner.
- One person maintains the project, so there should be little to write and to run.
- No paid tool and no external service.

## Considered Options

- An OpenAPI document written first, changed only by addition
- An OpenAPI document generated from the BFF code
- An OpenAPI document written first, with a version in the URL

## Decision Outcome

Chosen option: "An OpenAPI document written first, changed only by addition", because the screens need the contract months before the code, and additions keep old apps working without running two versions of the API.

**Two contracts, two treatments.** `api-contract/openapi.yaml` describes the API between the clients and the BFF. The API between the BFF and the backend has one consumer, in the same repository, so it is documented by the backend code and tested by running both. It follows the same conventions for money, dates, IDs and errors.

**Compatibility rules:**

- Adding an operation, an optional request field, a response field or an enum value is always allowed.
- Clients ignore unknown fields and have a fallback for unknown enum values.
- To replace something, add the new form next to the old one and mark the old one as `deprecated`, with an `x-sunset` date at least 90 days ahead. It can be removed after that date, once no supported app version uses it.
- While the contract is `0.x`, a break is allowed with a new minor version. It becomes `1.0.0` before the first app is installed in a store. From then on, a major version is not used to allow a break.
- The app sends `Client-Version` in every request. A version that is no longer supported receives 410 with `APP_UPDATE_REQUIRED`, and the app asks for an update.
- The BFF is published before the clients that need a new operation.

### Consequences

- Good, because screens, BFF and backend can be built at the same time.
- Good, because the same examples feed the documentation, the stubs and the tests.
- Good, because there is one version of the API to operate.
- Bad, because the document and the BFF code can diverge, so the BFF tests must check its responses against the contract.
- Bad, because old and new forms live together for at least 90 days.
- Bad, because enum values are added without a CI failure, so the fallback in the clients depends on their tests.

### Confirmation

- CI validates the document and checks every example against its schema.
- CI compares each pull request with its base and fails on a break without the version increase or the sunset date.
- CI checks that the examples agree with `domain-examples/`.
- BFF tests check real responses against the contract, starting in `bff-order-slice`.
- App tests read the examples and one response with an unknown field and an unknown enum value.

## Pros and Cons of the Options

### An OpenAPI document written first, changed only by addition

- Good, because the contract can be reviewed on its own.
- Bad, because the YAML is written by hand.

### An OpenAPI document generated from the BFF code

- Good, because the document always matches the code.
- Bad, because the screens would wait for the BFF, or for controllers with fake data.
- Bad, because an accidental change in the code becomes a change in the contract.

### An OpenAPI document written first, with a version in the URL

- Good, because a new version can change everything at once.
- Bad, because two versions of the API must run and be tested while one old app exists.
- Bad, because most changes are additions and need no version.

## More Information

- Related: [0002](0002-put-a-single-bff-in-front-of-the-backend.md), [0003](0003-build-the-dashboard-with-react-and-compose.md), [0004](0004-render-the-storefront-in-the-bff-with-typescript-in-the-browser.md).
- The 90 days are a starting point, to be adjusted when the app has real users.
- Real-time delivery is decided in the `be-order-slice` chunk, and authentication in `be-auth`.
- Revisit if a third party starts to use the API, or if deprecated forms pile up.
