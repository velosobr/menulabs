---
status: "accepted"
date: 2026-12-31
deciders: Lino Veloso
---

# Keep the web session in memory and in an HttpOnly cookie

## Context and Problem Statement

The backend signs people in with an access token of 15 minutes and a refresh token that is replaced on every use ([ADR 12](0012-sign-in-with-short-access-tokens-and-rotating-refresh-tokens.md)). The contract lets the refresh token travel in a cookie or in the body, and leaves the transport to `bff-auth`. The web dashboard is built first. Where does the browser keep the session, and what must the BFF do for it?

## Decision Drivers

- No token in the storage of the browser, in an address or in the console.
- Reloading the page does not ask for the password.
- Several tabs share one session, and a late renewal with an old token ends it.
- Another site cannot act in the name of the store owner.
- The contract does not change.

## Considered Options

- Access token in memory, refresh token in an `HttpOnly` cookie
- Both tokens in `localStorage`
- Only a session cookie, with both tokens kept by the BFF

## Decision Outcome

Chosen option: "Access token in memory, refresh token in an `HttpOnly` cookie", because a script that reaches the page finds nothing that works for more than 15 minutes, and the contract already describes it.

**The dashboard:**

- Keeps the access token in a variable of the tab, and asks for a new one when it opens or receives a 401.
- Renews one at a time in the whole browser, with the Web Locks API. Signing in and out use the same lock, because they also change the cookie.
- Tells the other tabs only that the session changed, through a `BroadcastChannel`, with no data.

**What `bff-auth` must do:**

| Requirement | Reason |
|---|---|
| With `COOKIE`, send the refresh token only in `Set-Cookie`, and `null` in the body | The page never sees it |
| `__Secure-` prefix, `HttpOnly`, `Secure`, `SameSite=Strict`, `Path=/api/auth`, no `Domain` | Only the routes of the session receive it |
| `Max-Age` of 60 days, renewed on each rotation | Same life as the session |
| Delete the cookie on sign-out and when a renewal answers 401. Never on a 5xx | A failure must not disconnect anyone |
| Under `/api/auth`, accept only `application/json`, and refuse an `Origin` that is not the dashboard | `SameSite` does not separate two subdomains |
| No CORS for other origins, and `Cache-Control: no-store` in every answer with a token | No other page or cache reads it |
| `Retry-After` in the 429 | The screen tells how long to wait |
| Serve the dashboard from an origin of its own, without the pages of the stores | A flaw in a store page must not reach the session |

### Consequences

- Good, because nothing in the browser can be copied and used later.
- Good, because protected requests use a header that no other site can send, so only `/api/auth` needs protection against forged requests.
- Bad, because each tab makes one more request when it opens.
- Bad, because a script inside the page can still act while it is open. The security policy, with scripts only from the same origin, is the barrier.
- Bad, because the page cannot tell "never signed in" from "the session expired" when it opens.

### Confirmation

- Tests open the published dashboard in Chrome with a real cookie and look for tokens and passwords in the storage, the address, the history and the console.
- Tests renew in several tabs together, against a server that ends the session when an old token is used again.
- `bff-auth` tests each line of the table above.

## Pros and Cons of the Options

### Both tokens in `localStorage`

- Good, because it is the simplest, and the tabs share it.
- Bad, because any script in the page can copy a session that lasts 60 days.

### Only a session cookie, with both tokens kept by the BFF

- Good, because the page never sees any token.
- Bad, because the BFF would need a store of sessions, and it has no database ([ADR 2](0002-put-a-single-bff-in-front-of-the-backend.md)).
- Bad, because every route that changes data would need protection against forged requests.

## More Information

- Requirement: LOJ-01 in `PRD.md`.
- Related: [0006](0006-write-the-client-api-contract-first-and-only-add-to-it.md), [0012](0012-sign-in-with-short-access-tokens-and-rotating-refresh-tokens.md).
- Revisit if the BFF gains a store of its own.
