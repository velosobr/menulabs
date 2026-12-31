---
status: "accepted"
date: 2026-12-31
deciders: Lino Veloso
---

# Let the Origin header choose how a session travels

## Context and Problem Statement

The web dashboard keeps the refresh token in a cookie that the page cannot read ([ADR 17](0017-keep-the-web-session-in-memory-and-an-http-only-cookie.md)). The app has no cookies and receives it in the body. Both use the same routes, and the request says which one it wants, in `refreshTokenDelivery`. A script inside the page could ask for the other one. How does the BFF deliver both without one being a way around the other? And how does the identity reach the backend, also in a live channel that outlives the access token?

## Decision Drivers

- A script in the dashboard never sees a refresh token.
- Another site, and the pages of the stores, cannot use the session.
- The contract does not change, and the BFF keeps no session.
- A new route that forgets the identity is closed, not open.

## Considered Options

- The `Origin` header decides, and the request only confirms
- The field of the request decides
- The `Client-Version` header of the app decides

## Decision Outcome

Chosen option: "The `Origin` header decides, and the request only confirms", because every browser sends it in a POST, and no page can remove or change it.

| Caller | Sign in and register | Renew and sign out |
|---|---|---|
| `Origin` of the dashboard | Only `COOKIE` | Reads only the cookie |
| Any other `Origin`, also `null` | 403 | 403 |
| No `Origin`: the app | Only `BODY` | Reads only the body |

- **The answer uses the channel of the question.** A token of the cookie never goes to a body, and a token of a body never becomes a cookie.
- **The dashboard has an address of its own**, `MENULABS_DASHBOARD_URL`. There, the BFF answers only `/api`, so a store page never opens next to the session.
- **The access token is forwarded, not read.** Each route of the dashboard receives it as a parameter and sends it to the backend, which decides. Without it, the answer is 401 before anything else. Public routes never forward it.
- **The live channel uses the token only to open.** After that, the backend checks the session before each delivery ([ADR 12](0012-sign-in-with-short-access-tokens-and-rotating-refresh-tokens.md)), and the BFF ends the channel when the backend does ([ADR 10](0010-keep-one-backend-stream-for-each-dashboard.md)).

### Consequences

- Good, because a flaw in the page does not give away a session of 60 days.
- Good, because the BFF does not need the signing key, and signing out has effect at once.
- Bad, because a browser that does not send `Origin` cannot sign in. All current ones do.
- Bad, because a program outside a browser can pretend to be either one. It only reaches sessions whose password or token it already has.
- Bad, because `deploy` must give the dashboard and the stores different addresses.

### Confirmation

- `SessionDeliveryTest` tries each format from each caller, and `SessionCookieTest` checks each attribute.
- `RequestOriginTest` attacks every route under `/api/auth` from other origins.
- `DashboardIdentityTest` calls every route of the dashboard without a token.
- `LocalEnvironmentTest` signs out with the channel open, against the real backend.

## Pros and Cons of the Options

### The field of the request decides

- Good, because it needs no rule in the BFF.
- Bad, because a script in the page sends `BODY`, or renews with the cookie, and reads the token.

### The `Client-Version` header decides

- Good, because only the app sends it today.
- Bad, because a page can send it too.

## More Information

- Requirements: LOJ-01 and SEG-05 in `PRD.md`.
- Revisit if the dashboard and the API get different origins, or if a third party needs to sign people in.
