---
status: "accepted"
date: 2026-12-25
deciders: Lino Veloso
---

# Use a single Gradle build for the monorepo

## Context and Problem Statement

The repository holds a backend, a BFF, a dashboard app and a shared Kotlin module, all built with Gradle. The storefront scripts and the web dashboard use npm and are not part of this decision. Should the Gradle areas form one build, or should each area have its own?

## Decision Drivers

- The backend, the BFF and the app all use the shared Kotlin module.
- One person maintains the project.
- IDE sync and local builds must stay fast as the number of modules grows.
- Each application must be deployable on its own.
- Apache-2.0 areas must not depend on AGPL-3.0 areas.
- Changing this decision later must be cheap.

## Considered Options

- A single Gradle build for all areas
- One Gradle build per area, connected as composite builds

## Decision Outcome

Chosen option: "A single Gradle build for all areas", because the areas share Kotlin code and one maintainer, so a single set of versions prevents incompatibilities and avoids repeated configuration.

The areas are kept apart by a check that runs on every module. It fails the build when a module depends on an area it should not use:

| Area | May depend on |
|---|---|
| `backend` | `backend`, `shared`, `api-contract` |
| `bff` | `bff`, `shared`, `api-contract` |
| `app` | `app`, `shared`, `api-contract` |
| `shared` | `shared` |
| `api-contract` | `api-contract` |

### Consequences

- Good, because a change in the shared module is built and tested with everything that uses it.
- Good, because there is one Kotlin version and one version catalog.
- Good, because deployment is not affected: each application still produces its own artifact.
- Good, because areas only share a few modules, so one can become a separate build without changing business code.
- Bad, because a Kotlin or Gradle upgrade affects every area at once.
- Bad, because the IDE loads the Android configuration even for backend work, until areas can be loaded selectively.
- Bad, because the check only sees dependencies between Gradle modules. Copied code and misplaced business rules still depend on review.

### Confirmation

- Every module runs `checkModuleBoundaries` as part of `./gradlew build`, without opting in.
- The configuration cache is on, and its problems fail the build.
- Each `*-scaffolding` pull request records the IDE sync time.

## Pros and Cons of the Options

### A single Gradle build for all areas

- Good, because modules depend on each other directly.
- Good, because the whole project opens in the IDE at once.
- Bad, because configuration work grows with the total number of modules, not only with the ones in use.

### One Gradle build per area, connected as composite builds

- Good, because each area loads only its own modules and plugins.
- Good, because each area can upgrade Kotlin and Gradle plugins on its own schedule.
- Bad, because settings and shared configuration are repeated in each build.
- Bad, because consuming a Kotlin Multiplatform module across builds is harder to set up and debug.

## More Information

- Related: [0001](0001-use-a-modular-monolith-for-the-backend.md), [0002](0002-put-a-single-bff-in-front-of-the-backend.md), [0003](0003-build-the-dashboard-with-react-and-compose.md).
- Selective loading of areas in the IDE is planned for the `app-scaffolding` chunk, when the Android plugin arrives.
- Revisit if syncing one area takes more than one minute with a warm cache, if an area needs a different Kotlin version, or if separate teams start to block each other. The one-minute limit is a starting point, to be adjusted with real measurements.
