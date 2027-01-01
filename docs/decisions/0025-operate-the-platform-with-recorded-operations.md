---
status: "accepted"
date: 2026-12-31
deciders: Lino Veloso
---

# Operate the platform with recorded operations

## Context and Problem Statement

Whoever runs MenuLabs needs to stop a store used for fraud and to help a person who lost the access. Without a way to do it, the database is changed by hand, with no record. Who may do it, what does a blocked store still do, and how do we know later what was done?

## Decision Drivers

- No route turns an account into an administrator.
- A blocked store stops selling at once, in every route, including the ones that do not exist yet.
- The record has no personal data, and the application cannot change it.
- Someone who pretends to be the owner must not receive the account.
- One person operates the system. There is no administrative screen.

## Considered Options

- Accounts listed in the configuration of the server
- Administrators in a table
- A fixed token in the configuration

## Decision Outcome

Chosen option: "Accounts listed in the configuration of the server", because only who already controls the server chooses the administrators, and every operation still belongs to a person.

- **Administrator.** A common account, listed by its ID in `MENULABS_ADMIN_ACCOUNT_IDS`. The e-mail does not work for this, because it is not confirmed: anyone could register the listed address first.
- **Every operation** needs a password typed in the last 5 minutes. The routes are under `/admin`, only in the backend. The BFF does not forward them.
- **Blocked store.** It stops completely. The public gets 404, as for a store that does not exist. Its members get 403, and the live channel ends. Nothing is deleted, and unblocking brings everything back.
- **One place.** An interceptor checks every route with `{storeId}`. The search by link and the open channel ask `StoreBlocks`.
- **Apart from the pause.** The pause belongs to the store. The block belongs to the platform, in the `admin` module, and the owner cannot undo it.
- **Record.** Each operation is saved in the same transaction, with IDs and values of closed lists. The user of the application only reads and adds. A trigger refuses changes, also from the owner of the tables. The log has a copy.
- **Lost password.** The administrator sends the recovery link of [ADR 21](0021-recover-access-with-links-sent-in-the-background.md), and never sees it.
- **Lost mailbox.** The change of the e-mail has two steps, 3 days apart. The first one warns the current address. A new password, set with a link sent to that address, cancels the change.

### Consequences

- Good, because a flaw that writes in the database does not create an administrator.
- Good, because a new route of a store respects the block without any code.
- Good, because the owner has time to stop someone who pretends to be them.
- Bad, because a new administrator needs a restart.
- Bad, because a store blocked by mistake cannot finish its open orders until it is unblocked.
- Bad, because the clients have no text of their own for a blocked store. The owner learns the reason to look for help by e-mail.
- Bad, because the administrator of the database server can still remove the trigger.

### Confirmation

- `AdminAccessTest` attacks every route under `/admin` without a session, with a common account and with an old password.
- `StoreBlockTest` attacks every route of a blocked store, and waits for the end of the open channel.
- `OperationRecordTest` tries to change the record as both users of the database.
- `AdminScriptTest` runs the script.

## Pros and Cons of the Options

### Administrators in a table

- Good, because a new one needs no restart.
- Bad, because the first one needs a manual change in the database, and any flaw that writes there gives the administration away.

### A fixed token in the configuration

- Good, because it is the simplest.
- Bad, because it does not say who acted, never expires, and is easy to copy.

## More Information

- Related: [0008](0008-isolate-stores-with-row-level-security.md), [0012](0012-sign-in-with-short-access-tokens-and-rotating-refresh-tokens.md), [0018](0018-keep-every-link-of-a-store.md), [0021](0021-recover-access-with-links-sent-in-the-background.md).
- `be-privacy` decides what the owner of a blocked store can still export or delete.
- Revisit with a second person operating the platform, or with an administrative screen.
