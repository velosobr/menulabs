---
status: "accepted"
date: 2026-12-31
deciders: Lino Veloso
---

# Recover access with links sent in the background

## Context and Problem Statement

A store owner who forgets the password needs a way back (LOJ-01). Anyone can type any e-mail in that form. How does a person recover the access without the form telling who has an account, and without giving others a way to disturb the owner?

## Decision Drivers

- The answer and its time are the same with and without an account.
- Nobody keeps the owner out by asking for links.
- Reading the database must not give access to any account.
- Changing the e-mail provider must not change code. No provider was chosen yet.
- One person operates the system.

## Considered Options

- Link sent after the answer, from a queue in memory
- Link sent before the answer, with a fixed wait
- Table of e-mails to send, read by a job

## Decision Outcome

Chosen option: "Link sent after the answer, from a queue in memory", because both cases run the same code until the answer, and a lost request only costs another one.

- **Request.** It checks the format, puts the e-mail in the queue and answers 202. Looking for the account comes later.
- **Link.** 256 random bits, stored as a SHA-256 hash. It lasts 1 hour and works once. It comes after the `#` of the address, which browsers do not send to servers.
- **Asking again** does not cancel the previous link. Otherwise, anyone could cancel the link of the owner. Using one cancels all.
- **Limit.** Up to 3 valid links for each account. When a request sends nothing, the owner already has a link that works.
- **Limit of the BFF.** For each network, 20 requests and 20 invalid links at once, then one of each every 3 minutes, counted as in [ADR 20](0020-count-requests-in-the-memory-of-the-bff.md).
- **Failure.** Three attempts. Then the link is deleted, so it does not count, and the log records the error without the address.
- **New password.** It ends every session of the account, including one that is being opened with the old password. The person signs in again.
- **Provider.** SMTP behind `EmailSender`, always encrypted outside the local environment. The provider is only configuration.
- **Text.** The e-mail never shows the name of the account, because whoever registers chooses it and may use the e-mail of someone else.

### Consequences

- Good, because the time does not depend on the account or on the e-mail server.
- Good, because an e-mail server that is down does not affect orders.
- Bad, because a restart loses the requests in the queue.
- Bad, because the person is not told when the e-mail fails.
- Bad, because whoever reads the inbox of the owner can take the account for 1 hour after a request.

### Confirmation

- `PasswordResetRequestTest` compares the answers, holds the e-mail server and asks many times at once.
- `PasswordResetTest` covers links that were used, expired or read from the database, and sessions that were open.
- `PersonalDataLeakTest` looks for the e-mail and the token in logs, metrics and traces.

## Pros and Cons of the Options

### Link sent before the answer, with a fixed wait

- Good, because nothing is lost in a restart.
- Bad, because a slow e-mail server goes beyond the wait and reveals the account.

### Table of e-mails to send, read by a job

- Good, because no request is lost.
- Bad, because it stores the link, or creates it in a job, for a rare case that the person solves by asking again.

## More Information

- Requirement: LOJ-01 in `PRD.md`.
- Related: [0012](0012-sign-in-with-short-access-tokens-and-rotating-refresh-tokens.md), [0017](0017-keep-the-web-session-in-memory-and-an-http-only-cookie.md), [0020](0020-count-requests-in-the-memory-of-the-bff.md).
- `deploy` chooses the provider.
- Revisit when an e-mail that cannot be repeated by the person exists.
