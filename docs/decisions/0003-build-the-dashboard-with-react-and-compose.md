---
status: "accepted"
date: 2026-12-24
deciders: Lino Veloso
---

# Build the dashboard with React for web and Compose Multiplatform for apps

## Context and Problem Statement

Store owners need to set up their store and handle orders from a phone or a computer. Android needs push notifications with the app closed, and iPhone users need access before an iOS app exists. Which technologies should the dashboard use, and which screens should each client have?

## Decision Drivers

- The dashboard must be accessible (NF-04) and work in phone browsers.
- Android must receive push notifications with the app closed (PAI-03).
- The project should demonstrate Kotlin Multiplatform and Compose Multiplatform in a real product.
- iOS should be cheap to add in M2.
- Limit the number of screens built twice.

## Considered Options

- React for web, Compose Multiplatform for Android, desktop and iOS
- Compose Multiplatform for every platform, including web
- Compose for Android only

## Decision Outcome

Chosen option: "React for web, Compose Multiplatform for Android, desktop and iOS", because it relies on a mature web platform for accessibility and phone browsers and still shares one codebase across the native apps.

To limit duplication, the web dashboard has all 16 screens and the app has only daily operations: login, order queue, order details, manual orders, history, availability and pausing the store. Android and desktop ship in M1. The iOS target compiles from the start and ships in M2.

### Consequences

- Good, because iPhone users can run their store from the browser in M1.
- Good, because Android, desktop and later iOS share one codebase.
- Good, because store setup is built only once, on the web.
- Bad, because daily operation screens are built and maintained twice.
- Bad, because React cannot use the shared Kotlin rules directly.
- Bad, because owners who start in the app must go to the web to set up the store.

### Confirmation

- Both clients pass the same contract examples.
- CI compiles the iOS target.
- The web design system passes an accessibility check and is reviewed at phone width.

## Pros and Cons of the Options

### React for web, Compose Multiplatform for Android, desktop and iOS

- Good, because each platform uses a technology suited to it.
- Bad, because the project has two UI stacks to learn, test and keep consistent.

### Compose Multiplatform for every platform, including web

- Good, because each screen is written once.
- Bad, because Compose for web was announced as Beta in 2025 and no stable release was found when this was decided.
- Bad, because its accessibility and download size on the web would have to be proven first.

### Compose for Android only

- Good, because it is the smallest scope.
- Bad, because store owners on iPhone or a computer would be left out of the pilot.

## More Information

- [Compose Multiplatform 1.9.0: Compose for web goes Beta](https://blog.jetbrains.com/kotlin/2025/09/compose-multiplatform-1-9-0-compose-for-web-beta/)
- Related: [0002](0002-put-a-single-bff-in-front-of-the-backend.md).
- Revisit when Compose for web is stable and its accessibility meets NF-04.
