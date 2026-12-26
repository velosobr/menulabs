---
status: "accepted"
date: 2026-12-26
deciders: Lino Veloso
---

# Build the app only when the Android SDK is present

## Context and Problem Statement

[ADR 5](0005-use-a-single-gradle-build-for-the-monorepo.md) keeps all Gradle areas in one build. The dashboard app needs the Android SDK, which takes gigabytes and fails the configuration of the whole build when it is missing. How can someone build only the backend, the BFF or the shared module without it?

## Decision Drivers

- Contributors to the backend must not install the Android SDK.
- The Docker images must build without it.
- The app must not be left out of CI by accident.
- The single build and its version catalog must stay.

## Considered Options

- Include the app only when the SDK is found
- A separate Gradle build for the app
- Require the SDK for everyone

## Decision Outcome

Chosen option: "Include the app only when the SDK is found", because it is a few lines in the settings file and changes nothing for who works on the app.

The app is included when `ANDROID_HOME` is set or `local.properties` exists, which Android Studio creates. Otherwise the build prints that the app was left out. The Android plugin is added to the build under the same condition.

### Consequences

- Good, because the backend is built with nothing but Java.
- Good, because the jobs that do not need the app are not slowed down by the Android plugin.
- Bad, because the same command builds different things on different machines.
- Bad, because a change in `shared/` can break the app without a local failure on a machine without the SDK.

### Confirmation

- The `app` job of CI builds the app modules by path, so it fails if they are not included.
- The other Gradle jobs run with an empty `ANDROID_HOME`.
- A change in `shared/` also runs the `app` job.

## Pros and Cons of the Options

### A separate Gradle build for the app

- Good, because no condition is needed.
- Bad, because versions and conventions would be repeated, which ADR 5 avoids.

### Require the SDK for everyone

- Good, because every machine builds the same modules.
- Bad, because it adds a large download to a change of one line in the backend.

## More Information

- Related: [0003](0003-build-the-dashboard-with-react-and-compose.md), [0005](0005-use-a-single-gradle-build-for-the-monorepo.md).
