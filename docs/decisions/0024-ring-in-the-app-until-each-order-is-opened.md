---
status: "accepted"
date: 2026-12-31
deciders: Lino Veloso
---

# Ring in the app until each order is opened on that device

## Context and Problem Statement

The app must repeat a sound until a new order is seen (PAI-02). It follows orders only while it is visible ([0014](0014-follow-orders-in-the-app-only-while-it-is-visible.md)), and the contract has no notion of "seen". The phone at the counter is often on silent because of the chats. What counts as seen, for whom, and how does the app ring?

## Decision Drivers

- With the queue on screen, no new order waits in silence.
- The sound never stops by itself, and never rings for something that the app cannot know.
- No change to the contract, which every client shares.

## Considered Options

- Seen when someone opens the order, on each device
- Seen when someone opens the order, for the whole store
- Seen when the order appears in the list

## Decision Outcome

Chosen option: "Seen when someone opens the order, on each device", because only a touch proves that someone is there, and opening an order in the kitchen does not mean that the counter took care of it.

- **For everyone:** an order that leaves `RECEIVED` stops ringing on every device.
- **Memory only:** the IDs of the seen orders last as long as the session. After the app closes, an order that is still `RECEIVED` rings again.
- **The sound:** the same on every system, every 4 seconds, without a limit. One sound serves all the waiting orders.
- **Android:** it plays as an alarm, so silent mode does not mute it. The volume buttons change the alarm volume while the app is open.
- **Desktop:** it uses the volume of the system.
- **Off the screen:** it stops at once. A lost connection does not stop it, because the order is still waiting.
- **The screen stays on** only while it rings.

### Consequences

- Good, because a forgotten order keeps calling.
- Good, because the rule is the same for Android, desktop and later iOS.
- Bad, because someone who leaves six orders unopened has to open all six, or accept them.
- Bad, because two devices ring for the same order until each one opens it, or one accepts it.
- Bad, because nothing rings in the background or in a minimized window, until `app-push` and `app-desktop`.

### Confirmation

- `OrderAlertTest` covers repetition, several orders, reconnection, another device and an app that leaves the screen.
- `SignedInAppTest` covers changing the store and signing out while it rings.

## Pros and Cons of the Options

### Seen when someone opens the order, for the whole store

- Good, because a single touch silences every device.
- Bad, because it needs a new operation in the contract, the backend and the BFF, and it would not work offline.
- Bad, because a curious touch in the kitchen silences the counter.

### Seen when the order appears in the list

- Good, because nobody has to touch anything.
- Bad, because the order appears by itself, so the sound would stop with nobody there.

## More Information

- Requirement: PAI-02 in `PRD.md`.
- Revisit in `app-desktop`, for the minimized window, and in `app-push`, so that both do not ring for the same order.
