---
status: "accepted"
date: 2026-12-30
deciders: Lino Veloso
---

# Sign in with short access tokens and rotating refresh tokens

## Context and Problem Statement

Store owners sign in with e-mail and password (LOJ-01). The database isolates the stores, but it trusts the store it receives ([ADR 8](0008-isolate-stores-with-row-level-security.md)), so the application must know who is asking. The dashboard stays open all day on the phone of the counter, often on a weak network. How long does a session last, how are the credentials kept, and how does a forgotten check not open a store?

## Decision Drivers

- A phone at the counter must not ask for a password in the middle of the service.
- A copied token must have a limited use, and the copy must be noticed.
- Reading the database must not give access to any account.
- A new route is closed until someone opens it.
- One person operates the system. No paid service, and no e-mail delivery yet.

## Considered Options

- Signed access token with a rotating refresh token, both created by the backend
- One opaque session token, read from the database in every request
- An identity provider, such as Keycloak or a paid service

## Decision Outcome

Chosen option: "Signed access token with a rotating refresh token", because it limits a copied token to minutes, notices a copied refresh token, and adds no service to operate.

- **Access token.** A JWT that lasts 15 minutes, signed with HMAC by the only application that reads it. It carries the account, the session and when the password was typed, and no personal data. The key comes from the environment, and the backend does not start without it.
- **Every request reads the session.** Signing out has effect at once, not after 15 minutes.
- **Refresh token.** 256 random bits, stored as a SHA-256 hash and replaced on every use. A session ends after 60 days without use, and has no maximum age.
- **Copies.** A used token is accepted until its successor is used, because the answer may have been lost. After that, using it ends the session.
- **Password.** Argon2id with 19 MiB and 2 passes. It has 8 to 128 characters and is not a common one. There are no rules about symbols.
- **Sensitive actions.** They need a password typed in the last 5 minutes. Renewing the token does not count.
- **E-mail.** It is not confirmed before using the store. `be-account-recovery` can add it.
- **Stores of an account.** There may be many, in a table of members read in every request. The token does not list them.
- **Tables without a store.** The four tables of accounts are exceptions to the isolation, listed with the reason. Only the accounts module reads them, and a test refuses SQL from other modules.
- **Closed by default.** One configuration lists the public routes. Any other route needs a session, and any route of a store needs membership. A store of someone else answers 404.

### Consequences

- Good, because losing the connection during a renewal does not disconnect the phone.
- Good, because changing the signing key only costs one renewal to each client.
- Good, because the modules write nothing to be protected.
- Bad, because each request of a store makes two more short reads.
- Bad, because the registration tells whether an e-mail has an account. Without e-mail delivery, the alternative is to pretend that it worked. The rate limit of the BFF reduces the abuse.
- Bad, because a copied refresh token works until its owner renews. If the owner never does, it lasts up to 60 days without use.
- Bad, because each password check takes 19 MiB, so only a few run at the same time.

### Confirmation

- `AccessTokenTest` covers expired, changed and unsigned tokens, and sessions that ended.
- `SignInTest` compares the answer and the time for an e-mail without an account.
- `SessionRenewalTest` covers the lost answer, simultaneous renewals and a copied token.
- `StoreAccessTest` attacks every route of a store with the token of another one.
- `PersonalDataLeakTest` looks for passwords and tokens in logs, metrics and traces.

## Pros and Cons of the Options

### One opaque session token

- Good, because it is simpler, and the session is already read in every request.
- Bad, because a copy works for as long as the session, and nothing notices it.

### An identity provider

- Good, because it brings e-mail confirmation, recovery and second factor.
- Bad, because it is one more application to operate and back up, or a monthly cost.

## More Information

- Requirements: LOJ-01 and SEG-08 in `PRD.md`. This is ADR 4 of its section 10.2.
- Related: [0002](0002-put-a-single-bff-in-front-of-the-backend.md), [0006](0006-write-the-client-api-contract-first-and-only-add-to-it.md), [0008](0008-isolate-stores-with-row-level-security.md), [0009](0009-send-order-changes-with-server-sent-events.md).
- `bff-auth` decides how the tokens reach the browser and the app.
- Revisit if another application needs to check the access token, or with a second factor.
