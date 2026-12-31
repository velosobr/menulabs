---
status: "accepted"
date: 2026-12-31
deciders: Lino Veloso
---

# Keep the app session in the protected storage of each system

## Context and Problem Statement

The app receives the refresh token in the body of the answer ([ADR 19](0019-let-the-origin-header-choose-how-a-session-travels.md)), and it is worth up to 60 days without use ([ADR 12](0012-sign-in-with-short-access-tokens-and-rotating-refresh-tokens.md)). It runs on Android and on macOS, Windows and Linux. Where does it keep the token, and who may use it, so that a bad network never asks for the password at the counter?

## Decision Drivers

- A copied file does not open the session on another device.
- The token never reaches a plain file, a backup, a log or the list of processes.
- Using an old refresh token after its successor ends the session, so only one renewal can happen at a time.
- Only the server or the person ends a session. A failure never does.
- No paid service, and few dependencies.

## Considered Options

- The protected storage of each system
- One encrypted file, with a key kept by the app
- Only in memory

## Decision Outcome

Chosen option: "The protected storage of each system", because the key stays with the system, bound to the device and to the person who uses it.

| System | Where |
|---|---|
| Android | File encrypted with AES-GCM, outside of the backup, with the key in the Android Keystore |
| macOS | Keychain |
| Windows | File encrypted with DPAPI, in the local folder of the user |
| Linux | Secret Service, through `libsecret` |
| None of them | Only in memory, until the app closes |

- **One owner.** One object keeps the tokens and renews them. Requests that fail together wait for the same renewal, which continues even if their screen closes.
- **Saved before used.** The new refresh token is stored before any request uses its access token. If the app stops in between, the old one still works.
- **The end.** Only a 401 with `UNAUTHORIZED` on the renewal, or signing out, ends the session. The screens and orders of that session are then discarded.
- **Signing out** forgets the session on the device first, and then tells the server. It works without a connection.
- **One app at a time on a computer.** A second process closes, because two would look like a copied token.
- **One entry for each API address**, so a development app never sends its session to another server.
- **JNA** calls the systems on the desktop. The app targets Java 17, and the native API of Java arrived in 22.

### Consequences

- Good, because the counter opens again after a power cut without a password.
- Good, because the same rules serve Android, desktop and later iOS. Only the storage changes.
- Bad, because on Windows and Linux another program of the same user can read the entry. The systems offer nothing better to an app that is not packaged for their stores.
- Bad, because a macOS app without a signature asks for the Keychain password after each update, until `app-desktop` signs it.
- Bad, because a Linux without the Secret Service asks for the password each time the app opens.
- Bad, because signing out offline leaves the session on the server until it expires, although nobody has its token.

### Confirmation

- CI stores, reads and deletes an entry on macOS, Windows and Linux, and looks for the text in the files.
- A test on an Android emulator does the same with the Android Keystore. It does not run in CI.
- The tests of the session run against a server that ends it when an old token is used again.
- `OrderJourneyTest` signs in, renews and signs out against the real BFF and backend.

## Pros and Cons of the Options

### One encrypted file, with a key kept by the app

- Good, because it is the same code everywhere.
- Bad, because whoever copies the file copies the key too.

### Only in memory

- Good, because there is nothing to steal.
- Bad, because the counter needs the password after each restart.

## More Information

- Requirement: LOJ-01 in `PRD.md`.
- Related: [0014](0014-follow-orders-in-the-app-only-while-it-is-visible.md), [0017](0017-keep-the-web-session-in-memory-and-an-http-only-cookie.md).
- Revisit when the app moves to Java 22 or newer, or when iOS keeps a session.
