---
status: "accepted"
date: 2026-12-30
deciders: Lino Veloso
---

# Follow orders in the app only while it is visible

## Context and Problem Statement

The app receives order changes through a connection that stays open, and comes back with its last cursor after a drop ([0009](0009-send-order-changes-with-server-sent-events.md)). The owner switches to WhatsApp and to the camera all day, and Android limits the network of apps in the background. What does the app do with the connection when it leaves the screen, and when it returns?

## Decision Drivers

- No order can be hidden when the app returns (NF-03).
- The battery must last the whole shift.
- One recovery path is easier to prove than two.
- The alert with the app closed already has its own channel, push (PAI-03).

## Considered Options

- Close the connection and continue from the last cursor
- Keep it open with a foreground service
- Close it and load the queue again on return

## Decision Outcome

Chosen option: "Close the connection and continue from the last cursor", because returning to the app becomes the same case as a network drop, which is already covered.

- **Leaving:** the connection closes after 5 seconds, so that turning the phone does not close it.
- **Returning:** the last list appears at once, and the app asks for everything since its last cursor, without waiting for the time of the next attempt.
- **Old cursor:** the server answers `CURSOR_EXPIRED`, and the app loads the queue again.
- **Orders stay in memory only.** After the system closes the app, it starts from the queue.

### Consequences

- Good, because the app uses no network or battery in the background.
- Good, because Android needs no extra permission and no fixed notification.
- Good, because Android, desktop and iOS follow the same rule.
- Bad, because nothing warns the owner while the app is in the background, until `app-push`.
- Bad, because a minimized desktop window also stops following. A sound alert there needs a different rule, to be decided with it.

### Confirmation

- `OrderFeedTest` covers the return after seconds and after an hour, with orders that arrived in between.
- `OrdersViewModelTest` covers the screen that stops and starts again, and the device that is turned.

## Pros and Cons of the Options

### Keep it open with a foreground service

- Good, because a new order arrives with the app in the background.
- Bad, because it needs a permission, a fixed notification and code only for Android.
- Bad, because it uses the battery all day, for something push already solves.

### Close it and load the queue again on return

- Good, because there is no cursor to keep.
- Bad, because it is a second recovery path, and downloads every open order each time.

## More Information

- Requirements: NF-03, PAI-01 and PAI-03 in `PRD.md`.
- Related: [0003](0003-build-the-dashboard-with-react-and-compose.md), [0009](0009-send-order-changes-with-server-sent-events.md).
- Revisit in `app-order-queue`, when the alert has sound, and in `app-desktop`.
