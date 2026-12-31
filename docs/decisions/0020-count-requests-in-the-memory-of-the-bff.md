---
status: "accepted"
date: 2026-12-31
deciders: Lino Veloso
---

# Count requests in the memory of the BFF

## Context and Problem Statement

Sign-in, order creation and order status need a request limit (SEG-05). Mobile networks put many customers behind one address, so a limit for each address blocks people who did nothing. A limit for each account lets anyone lock the owner out in the middle of the service. The BFF has no database ([ADR 2](0002-put-a-single-bff-in-front-of-the-backend.md)). What is counted, and where?

## Decision Drivers

- Guessing passwords must be slow, for one account and for many.
- Someone who shares a network with an attacker still signs in and orders.
- An attacker must not keep the owner out.
- The caller cannot choose how it is counted.
- One person operates the system. No paid service.

## Considered Options

- In the memory of the BFF
- In Redis
- In the database of the backend
- In the proxy in front of the BFF

## Decision Outcome

Chosen option: "In the memory of the BFF", because there is one instance, the count only matters for minutes, and it adds nothing to operate.

| What | Counted by | At once | Then |
|---|---|---|---|
| Wrong password | E-mail and network | 5 | 1 per minute |
| Wrong password | E-mail | 50 | 1 per minute |
| Sign-in | Network | 100 | 1 every 10 seconds |
| Registration | Network | 20 | 1 every 3 minutes |
| Wrong password when confirming it | Account | 5 | 1 per minute |
| Order | Network and store | 30 | 1 every 15 seconds |
| Order status | Network | 600 | 10 per second |

- **The tight limit joins e-mail and network.** The neighbors of an attacker have other e-mails, and the owner has another network.
- **Only mistakes count** where a password is checked. The attempt is spent before the check and returned when the password is right, so simultaneous attempts do not pass.
- **Attempts return little by little.** A fixed window allows twice as many around its end.
- **The network is the address of the connection.** `X-Forwarded-For` counts only when the connection comes from a proxy of `MENULABS_TRUSTED_PROXIES`, and only the part that the proxy added. In IPv6, the first 64 bits are one network.
- **The memory has a limit** of 100 thousand keys for each row. Then the ones furthest from being blocked leave first. The keys are hashes, so no e-mail or address stays in memory as text.

### Consequences

- Good, because one blocked person does not block the neighbors or the owner.
- Good, because sessions that are already open are not affected.
- Bad, because a restart forgets the count.
- Bad, because two instances would allow twice as much.
- Bad, because an attacker with many networks can delay a new sign-in to one account. One attempt returns each minute.
- Bad, because behind a proxy that is not in the list everyone is one network. It blocks too much, instead of protecting too little.
- Bad, because it does not stop a flood of traffic. That belongs to the network, in `deploy`.

### Confirmation

- `RequestLimitTest` covers simultaneous attempts, the slow return and a full memory.
- `SignInLimitTest` covers a neighbor in the same network, the owner in another one, and forged headers.
- `LocalEnvironmentTest` reaches the limit against the real backend.

## Pros and Cons of the Options

### In Redis

- Good, because it survives a restart and serves many instances.
- Bad, because it is one more service to run, secure and watch.

### In the database of the backend

- Good, because it already exists.
- Bad, because each attack becomes writes in the database that has the orders.

### In the proxy in front of the BFF

- Good, because it refuses before reaching the application.
- Bad, because the proxy knows the address, but not the e-mail, the account or whether the password was right.

## More Information

- Requirement: SEG-05 in `PRD.md`.
- The numbers are a starting point, to be reviewed with the traffic of the pilot.
- Revisit with a second instance of the BFF.
