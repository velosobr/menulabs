# Contributing

Thank you for your interest in MenuLabs.

## What is open today

**Issues are welcome.** Bug reports, questions and ideas all help, in English or Portuguese.

**External pull requests are not accepted yet.** The contribution agreement is still being defined, and code cannot be merged before it exists. This page will change when that happens.

For security problems, follow [SECURITY.md](SECURITY.md) instead of opening an issue.

## Working on the code

Activate the pre-commit hook once per clone:

```sh
git config core.hooksPath .githooks
```

It blocks commits that contain secrets. It uses [Gitleaks](https://github.com/gitleaks/gitleaks#installing) if it is installed, or Docker otherwise.

To test the hook, with both Gitleaks and Docker available:

```sh
.githooks/test/pre-commit.test.sh
```

If a secret reaches GitHub, revoke it, even if a later commit removes it.

## What blocks a merge

Every change enters `main` through a pull request. The `ci-ok` check summarizes these jobs, and it passes only when each one passed or did not apply:

| Job | Runs when | Fails when |
|---|---|---|
| `changes` | Always | The map of areas is wrong |
| `secrets` | Always | Any commit of the pull request contains a secret, even if a later commit removes it |
| `gradle-build` | A Gradle area is affected | The build or a test fails, or a module crosses a boundary |
| `dependency-graph` | A Gradle area is affected | The dependencies cannot be sent to GitHub |
| `dependency-review` | Always | A new dependency has a high or critical vulnerability |
| `design` | `design/` changes | A token is invalid, a color has low contrast, or a generated file is out of date |
| `api-contract` | `api-contract/` or `domain-examples/` changes | The contract or an example is invalid, or a change breaks the clients |
| `app` | `app/`, `shared/`, `design/`, `api-contract/` or `domain-examples/` changes | The app does not build for Android, desktop or iOS, or a test or the Android lint fails |
| `app-protected-storage` | The app is affected | macOS, Windows or Linux does not store, protect or delete a secret of the app |
| `web` | `web/`, `design/`, `api-contract/` or `domain-examples/` changes | The dashboard does not build, a test fails, a folder crosses a boundary, a text is outside its folder, or a component or the published page breaks the security policy or the accessibility rules |
| `storefront` | `storefront/`, `rules-ts/` or the BFF is affected | A script or style is too heavy, the types or the lint fail, or a page breaks the security policy or the accessibility rules, needs scripts to be read, calls a third party, does not notice that the store closed, or takes more than 3 seconds on simulated 4G |
| `local-environment` | The backend, the BFF, the storefront, the app, `compose.yaml` or `.dockerignore` is affected | An image does not build, a service does not become healthy, an answer of the BFF does not follow the client contract, an order made in the browser is not saved, is lost, repeated, late or in the wrong store on the screen of the app, or the logs show a customer |

CodeQL runs separately on every pull request. Medium and low severity findings are shown, but do not block.

On `main`, every area is verified.

## Design tokens

Colors, sizes and times live in `design/menulabs.tokens.json`. After changing it, generate the CSS and the Kotlin file and run the tests, with Node 22 or later:

```sh
node design/build.mjs
node --test design/build.test.mjs
```

## API contract

`api-contract/openapi.yaml` describes the API between the clients and the BFF, and is written before the code. With Node 22.13 or later:

```sh
cd api-contract
npm ci
npm run check
npm run docs
```

The last command creates `dist/index.html`, a Swagger page that opens without a server.

`npm run stub` answers at http://localhost:8081/api with the examples of the contract. `npm run stub APP_UPDATE_REQUIRED` answers every request with that error.

The BFF tests check each answer with `ClientContract.assertFollows`. A field that is missing, unknown or of the wrong type fails the build. `:bff:localEnvironmentTest` does the same with the real backend, and needs the local environment running.

Only add to the contract. A change that breaks clients needs a new minor version while the contract is `0.x`. The rules are in [ADR 6](docs/decisions/0006-write-the-client-api-contract-first-and-only-add-to-it.md).

## Web dashboard

With Node 24 (`nvm use` inside `web/`) and Google Chrome:

```sh
cd web
npm ci
npm run dev:stub
npm run check
```

`dev:stub` opens http://localhost:5173 with a stub of the API, without a backend. Sign in with `dono@example.com` and `example-password`, or create an account. To change the password, open http://localhost:5173/reset-password#token=example-reset-token. The accounts last until the server stops. `npm run dev` uses the BFF of the local environment instead, where the [sample account](#accounts-and-access) is the same. Types and routes are generated by these commands and are not versioned.

### Components and texts

The catalog shows every common component, without a backend. It follows the theme of the system and is not part of the published dashboard:

```sh
npm run catalog
```

It opens at http://localhost:5174. When you create a screen:

- Use the components of `src/core/ui`, and the colors and sizes of `src/index.css`. They stand on native elements ([ADR 16](docs/decisions/0016-write-the-dashboard-components-on-native-elements.md)).
- Put the route of the tabs inside `DashboardShell`, and each screen inside `Page`. A `Page` with `back` hides the tabs on a phone. `createLink` of the router turns `TabLink`, `RowLink`, `ButtonLink` and `IconLink` into links of a route.
- Show `ConfirmDialog` and `Sheet` only while they are open: `{open && <Sheet ... />}`. The focus returns by itself.
- A part of a single screen stays with the feature. When a second one needs it, move it to `src/core/ui` and add an example to `catalog/sections`. CI fails without the example.
- Texts go in `src/core/texts/pt-BR`, one file for each area, including the ones only a screen reader says. A text in the code fails CI. For another language, add a folder with the same texts to `src/core/texts/language.ts`.

`npm run test:catalog` opens each section in Google Chrome, in both themes, on a phone and on a computer. It fails when a text has a contrast below 4.5, something has no name, the focus is invisible, cut or trapped, something that can be clicked has less than 44 px, the page is wider than the screen, or a text is cut at 200%. The screenshots and `catalog-accessibility.json` are in `dist-screenshots/`.

### Session

The access token stays in the memory of the tab, and the refresh token in a cookie that the page cannot read ([ADR 17](docs/decisions/0017-keep-the-web-session-in-memory-and-an-http-only-cookie.md)). When you create a screen:

- Put its route inside `src/app/routes/_dashboard`. It is then protected, and the person returns to it after signing in.
- Ask for data with `session.request`, of `src/core/session`. It sends the access, renews it once and repeats the request. The screen does not handle the end of the session.
- Give `Form` the `failure` of the request, so that the focus goes to the field that the server refused.
- A form with a password does not use a mutation of React Query, which would keep the password in memory. Use `useSubmission`, like the screens of `src/features/access`.
- Never put a token, a password or an e-mail in an address, in the storage of the browser or in the console.

`npm run test:access` opens the published dashboard in Google Chrome, with a real cookie and several tabs. It also checks each situation of the approved design, and leaves the screenshots in `dist-screenshots/`. After `npm run build`, `npm run test:local-access` does the same against the BFF and the backend of the local environment.

## Storefront

The BFF renders the HTML of the store pages. The styles, icons and browser code are in `storefront/`, and the build of the BFF packs them, so it needs Node 24:

```sh
cd storefront
npm ci
npm run check
npm run test:pages
```

The last command starts the BFF with sample stores and opens the pages in Google Chrome. The screenshots and the performance reports are in `storefront/dist-pages/`. To see the same pages while you work, run `./gradlew :bff:bootTestRun` and open http://localhost:8082/forno-da-vila.

With the local environment running, http://localhost:8081/brasa-27/checkout sends a real order, and `npm run test:local-order` does the same in Chrome and looks for it in the backend, with the [sample account](#accounts-and-access).

To measure the pages on a real Android phone, turn on USB debugging, connect the phone by cable, leave Chrome open on it, and run this with the local environment running:

```sh
npm run measure:phone
```

It limits the network as CI does, uses the processor of the phone as it is, and fails when a page takes more than 3 seconds. The table goes to `storefront/dist-pages/phone.md`. It opens its own tabs and never reads the others. An emulator is refused, because its numbers say nothing about a phone; `-- --rehearsal` tries the command on one.

The reasons are in [ADR 11](docs/decisions/0011-write-the-storefront-with-kotlinx-html-and-plain-typescript.md). When you create a page:

- Write it in `bff/.../storefront/page`, with `PageRenderer`. It brings the colors, the security policy and the texts.
- Everything the customer reads or follows is in the HTML. Scripts only improve it.
- Interface texts go in `StorefrontTexts`. Scripts have no text: they show what is already in the HTML.
- Rules that the browser previews, such as the price, go in `rules-ts/`, tested with `domain-examples/`. The server always decides.
- The files of `storefront/dist/` are generated and not versioned.
- The scripts of a page have at most 30 KB compressed, and the styles 15 KB.
- What a customer types goes only in the body of the request: never in an address, in the storage of the browser or in the console. There are two exceptions. The note of an item stays in the `sessionStorage` of the tab until the order is sent. The name, the phone and the address stay in the `localStorage` when the customer asks for it, in `remember.ts`: only in that store, for 90 days since the last order, and never the payment. A button that sends any of it starts disabled, and the script enables it.
- Pages never call third parties. Fonts, icons and scripts come from the BFF.
- A photo goes through `photo`, with `sizes` equal to its width on the screen. Only the cover has priority; the others use `loading="lazy"`.

On the page of a product, the server writes the rule, the counter and the errors of each group once for every size that changes them, and the script shows the ones of the chosen size. "Adicionar" fires `item-ready` on the form, with an `OrderRequestItem` of the contract and the unit price that the customer saw. It never fires with an invalid choice. `storefront.ts` puts it in the cart and opens the cart. The menu of the contract is at http://localhost:8082/exemplos, and `product.test.mjs` makes there every choice of `domain-examples/product-price.json`.

The cart is in the `localStorage`, one for each store, for 7 days since the last change. Use it only through `cart.ts`: every change reads the storage again, so that one tab does not erase what another added, and what cannot be read is an empty cart. It keeps identifiers, units, the price that the customer saw and the names, never the note. The page of the cart receives the whole menu, in `CartData`, and takes the name, the photo and the price from it.

The server sends the pieces of the cart in `<template>` elements, with places such as `{name}`. `fromTemplate` fills them with text, never with markup. "Continuar" fires `order-ready` on the form, and `storefront.ts` opens the checkout, unless a test cancels the event. It never fires with an order that the server would refuse for both delivery and pickup.

A line of the cart is edited in the page of its product, at `?item=` and the random id of the line. `cart-page.ts` leaves out of the order, and in sight, what can no longer be ordered, and keeps the price that the customer saw until they press "Continuar" or edit the item.

The checkout reads the same cart, and sends only what can be ordered. What it shows comes from `menu.ts`, shared with the cart. The cart is emptied only when the server confirms the order. The confirmation stays in the `sessionStorage` of the tab, without anything that the customer typed, so that a reload does not look like an empty cart. Tests open it with `checkoutOf`, in `checkout-tools.mjs`.

`order-form.ts` reads the form as a `PlaceOrderRequest` and shows each problem in its field, also the ones that the server sends back, by the `path` of the contract. `priceOrder` checks the rules before the request. A new field of the order goes in `FIELDS`. Each part of the form needs its own `id`, because `refresh.ts` replaces a part whose children look the same, with what the customer typed.

An order has one key, in `order-key.ts`, kept in the `localStorage` until the store has the order, for up to 2 hours. Reloading, or changing the order after a failure, keeps the key, so the server can tell whether the first one arrived. One tab sends at a time. `order-changes.ts` compares what the customer saw with the current menu, and asks before sending another total. A new reason needs a template in `changeTemplates`.

An open store, product, cart or checkout page reads itself again every 60 seconds while it is visible, and when the customer returns to it. `refresh.ts` changes only the parts that are different, found by their `id`, so a new part that changes with time needs one. On the page of a product, `assembleProduct` keeps the choices during the change and names the ones that sold out. An answer with nothing new is a 304 without a body.

## From the storefront to the app

One test orders in Chrome, on the pages of the storefront, and waits for each order on the screen of the app. With the local environment running, and Node 24, Google Chrome and the Android SDK installed:

```sh
(cd storefront && npm ci)
./gradlew :app:dashboard:localEnvironmentTest
```

The app signs in with the [sample account](#accounts-and-access), like an owner. The test also cuts its connection while customers order, and makes the server refuse its access token. The times are in `app/dashboard/build/order-journey.md`. Each order has up to 5 seconds, and half of them have up to 1 second: without the second limit, a broken signal inside the backend would go unnoticed, because it also reads the changes every 3 seconds.

## Dashboard app

The app needs the Android SDK, found through `ANDROID_HOME` or `local.properties`. Without it, the build leaves the app out and builds everything else ([ADR 7](docs/decisions/0007-build-the-app-only-when-the-android-sdk-is-present.md)).

Start the local environment, and open the app on the desktop, or on an Android device or emulator:

```sh
docker compose --profile full up --build --wait

./gradlew :app:dashboard:run

adb reverse tcp:8081 tcp:8081
./gradlew :app:android:installDebug
```

Sign in with the [sample account](#accounts-and-access) and choose a store. The app remembers both, so this happens once. To use another address on the desktop, add `-Pmenulabs.api-url`; each address has its own session. The app opens the web dashboard at `menulabs.dashboard-url`, to create an account or recover the password. It closes the connection when it leaves the screen ([ADR 14](docs/decisions/0014-follow-orders-in-the-app-only-while-it-is-visible.md)).

To work without a backend, use the examples of the contract instead. The live channel sends one order and then stays silent, so the app reconnects every few seconds:

```sh
cd api-contract
npm ci
npm run stub
```

`./gradlew --project-dir app build` runs what CI runs.

### Session

When you create a screen:

- Ask for data with the client of `signedInWith`. It sends the access token, renews it once and repeats the request, also in the live channel. The screen knows nothing about it.
- A route without a session uses the common client. Only the sign-in does.
- When the session ends, `DashboardApp` discards every screen and ViewModel. Keep nothing of a store outside of them.
- A password stays in the state of the ViewModel, never in `rememberSaveable` or `SavedStateHandle`. Classes that carry a password or a token are not data classes.
- Never write to the device outside of `SecretStore`, or to the log. The build fails.

### Protected storage

The app keeps its session in the protected storage of each system ([ADR 22](docs/decisions/0022-keep-the-app-session-in-the-protected-storage-of-each-system.md)). The first command tests the one of your computer, as CI does on macOS, Windows and Linux. The second one needs an Android device or emulator, and does not run in CI, so run it when you change `KeystoreSecretStore`:

```sh
./gradlew :app:dashboard:protectedStorageTest

./gradlew :app:dashboard:connectedAndroidDeviceTest
```

### New order alert

With the queue on screen, the app rings every 4 seconds until someone opens each new order on that device, or until the order is no longer "Recebido" ([ADR 24](docs/decisions/0024-ring-in-the-app-until-each-order-is-opened.md)).

- On Android it uses the alarm volume, so it also rings on silent. On the desktop it uses the volume of the system.
- It is quiet with the app in the background or the window minimized, because the connection closes too.
- An order that appears beside the list, without anyone choosing it, still rings.
- To change the sound, edit `app/dashboard/sounds/new_order.py` and run it from the root of the repository:

```sh
python3 app/dashboard/sounds/new_order.py
```

### Serving an order

The app offers the next step of each order, in the detail and on the card of the queue. They are off by default, because the BFF does not answer to them yet. To see them with the examples of the contract, start the stub and run:

```sh
./gradlew :app:dashboard:run -Pmenulabs.order-actions=true
```

- `nextAction` and `wayOut`, in `OrderAction.kt`, decide what is offered, from `nextStatuses` and the payment. A new step goes there, never in a screen.
- `OrderChanger` sends the change, and reads the order again before saying that it failed ([ADR 29](docs/decisions/0029-ask-the-server-before-saying-that-a-change-failed.md)). Never show a state that the server did not confirm.
- An action that cannot be undone asks first. The next button appears where the last one was, so each order ignores touches for 1 second after a change.
- A finished order leaves only its ID and version in memory. Classes with data of the customer hide it in `toString`.
- The message for the customer is in `CustomerMessage.kt`. It never shows what the store wrote about another reason.

### Components and texts

The catalog shows every shared component, in both themes and with a large font:

```sh
./gradlew :app:catalog:run

adb shell am start -n io.github.velosobr.menulabs/.CatalogActivity
```

On Android it also has its own icon, "Catálogo", next to the development app. To open a single section, add `--args="'Avisos'"` on the desktop or `--es section Avisos` on Android. The published app does not have the catalog.

When you create a screen:

- Use the components of `core/presentation/component`, and the colors and sizes of the theme.
- Put the screen inside `DashboardShell`, and a list with a detail inside `ListDetail`. They choose the layout from the available width.
- A part of a single screen stays with the screen. When a second one needs it, move it to the components and add an example to `app/catalog`. The build fails without the example.
- The tests draw each example and fail when a text has a contrast below 4.5, is cut at 200% on a phone of 360 dp, or when something that can be touched has less than 48 dp or no name.
- Texts go in `composeResources/values/strings.xml`, including the ones only a screen reader says. A text in the code fails the build. Sample texts go in files that end with `Previews.kt`.
- For another language, add a folder such as `values-en` with all the texts. The build fails when one is missing.

## Tables and stores

The database isolates every store ([ADR 8](docs/decisions/0008-isolate-stores-with-row-level-security.md)). The build fails when a table does not follow these rules:

```sql
CREATE TABLE catalog.products (
    store_id uuid NOT NULL,
    id       uuid NOT NULL,
    PRIMARY KEY (store_id, id)
);
ALTER TABLE catalog.products ENABLE ROW LEVEL SECURITY, FORCE ROW LEVEL SECURITY;
CREATE POLICY store_isolation ON catalog.products USING (store_id = current_setting('menulabs.store_id')::uuid);
GRANT SELECT, INSERT, UPDATE, DELETE ON catalog.products TO menulabs_app;
```

- The first migration of a module also runs `CREATE SCHEMA` and `GRANT USAGE ON SCHEMA ... TO menulabs_app`.
- Foreign keys and unique rules include `store_id`.
- Business code runs inside `StoreTransactions.inStore`. Without a store, the database answers with an error.
- Add rows of the new table to `backend/app/src/test/resources/store-isolation/<module>.sql`. The attacks of `StoreIsolationTest` then cover it.
- A table that belongs to no store goes in `sharedTables`, in `StoreTableRules.kt`, with the reason. The code that reads it must check who is asking.
- A module only reads and writes the tables of its own schema. SQL on the schema of another module fails the build.
- A migration that changes existing rows, or adds a foreign key to an existing table, runs between `NO FORCE ROW LEVEL SECURITY` and `FORCE ROW LEVEL SECURITY` on the tables involved.

## Accounts and access

Every route of the backend needs a session, and every route under `/stores/{storeId}` also needs an account that belongs to the store ([ADR 12](docs/decisions/0012-sign-in-with-short-access-tokens-and-rotating-refresh-tokens.md)). You write nothing for that. Without a session the answer is 401, and for the store of someone else it is 404.

- A public route goes in `publicRoutes`, in `SecurityConfig.kt`, and in the list of `StoreAccessTest`, which attacks all the others.
- A connection that stays open asks `StoreAccess` again before each delivery.
- A route that needs the password again has `@SensitiveAction`. It answers 403 with `REAUTHENTICATION_REQUIRED` when the password was typed more than 5 minutes ago.
- Classes that carry a password or a token are not data classes, because their text would show it.

The BFF forwards the access token and never reads it ([ADR 19](docs/decisions/0019-let-the-origin-header-choose-how-a-session-travels.md)):

- A route of the dashboard in the BFF takes an `AccessToken` parameter and sends it to the backend. Without a token, the answer is 401. `DashboardIdentityTest` attacks every route under `/api` that is not in its list of public ones.
- A browser is recognized by the `Origin` header and only gets the cookie. The app only gets the body.
- A client opens the live channel with the token in the `Authorization` header, never in the address. The channel outlives the token and ends when the person signs out.
- `MENULABS_DASHBOARD_URL` is the address of the dashboard. Only `/api` answers there. Locally it is http://localhost:5173, and outside the local profile the BFF does not start without it.

A change of the password ends the sessions in the same transaction. Code that opens a session after checking a password locks the account and compares the stored password again, as `Accounts.signIn` does.

The BFF limits wrong passwords, registrations, orders and order status, counted in its memory ([ADR 20](docs/decisions/0020-count-requests-in-the-memory-of-the-bff.md)). A new route that checks a password uses `PasswordLimits`, and a new public one goes in `PublicRouteLimits`. Behind a proxy, `MENULABS_TRUSTED_PROXIES` lists its address or range. Without it, everyone counts as the proxy.

The local environment starts with Brasa 27 and Massa da Praça. Their owner signs in with `dono@example.com` and `example-password`, and a new account has no store.

Outside the local profile, the backend also needs `MENULABS_AUTH_SIGNING_KEY`, with at least 32 random bytes. To change it, restart with another value: clients renew their access tokens by themselves.

### Recovering an account

`POST /auth/password-reset-requests` sends a link to the dashboard, valid for 1 hour ([ADR 21](docs/decisions/0021-recover-access-with-links-sent-in-the-background.md)). To see it, start the local environment and `npm run dev` in `web/`, tap "Esqueci minha senha" with `dono@example.com`, and open the mailbox at http://127.0.0.1:8025.

- The answer goes out before the backend looks for the account. Do not put anything in the request that depends on it, not even a log.
- `POST /auth/password-resets` sets the new password with the token of the link. It works once, and ends every session and every other link of the account.
- An account has at most 3 valid links. After that, nothing is sent, and the previous ones still work.
- Another e-mail uses `EmailSender`. It has a version in plain text, and never shows a text that someone else could have written, such as the name of the account.
- Tests use `TestInbox`, which keeps the e-mails in memory and can fail or wait.

Outside the local profile, the backend does not start without `MENULABS_SMTP_HOST`, `MENULABS_EMAIL_FROM` and `MENULABS_DASHBOARD_URL`. `MENULABS_SMTP_PORT` is 587 by default, and `MENULABS_SMTP_USERNAME` and `MENULABS_SMTP_PASSWORD` are the ones of the provider. The server must accept STARTTLS.

## Operating the platform

An administrator helps people and stops stores without touching the database ([ADR 25](docs/decisions/0025-operate-the-platform-with-recorded-operations.md)). The script needs `curl` and `jq`, and asks for the e-mail and the password:

```sh
backend/scripts/admin.sh whoami
backend/scripts/admin.sh store brasa-27
backend/scripts/admin.sh block brasa-27 OTHER
backend/scripts/admin.sh unblock brasa-27
backend/scripts/admin.sh operations
```

To create an administrator, register a common account and list its ID, which `whoami` shows, in `MENULABS_ADMIN_ACCOUNT_IDS`. More than one ID is separated by commas. Then restart the backend. In the local environment:

```sh
MENULABS_ADMIN_ACCOUNT_IDS=the-id docker compose --profile full up --wait
```

- The script calls the backend, not the BFF. `MENULABS_BACKEND_URL` is its address, http://127.0.0.1:8080 by default. For a server, open an SSH tunnel to it. Never publish the port of the backend.
- `recovery-link` sends the link to the mailbox of the person. Nobody else sees it. When the account already has 3 valid links, nothing is sent, and the previous ones still work.

A person who lost the mailbox needs another e-mail. This is where someone could pretend to be the owner of a store:

1. Talk to the person through a contact that you already had, such as the WhatsApp of the store. Never use one that came with the request.
2. Run `backend/scripts/admin.sh change-email`. The current address receives a warning. If its owner sets a new password with "Esqueci minha senha", the change is cancelled.
3. After 3 days, run `backend/scripts/admin.sh finish-email-change`. Every session ends, and a recovery link goes to the new address. `cancel-email-change` gives up.

A blocked store stops completely, and nothing is deleted. The public gets 404, and its members get 403, with `STORE_BLOCKED`, which has its own text in the dashboard and in the app. The live channel ends within 5 seconds. The owners receive an e-mail, without the reason. The block is not the pause of the owner, who cannot undo it.

- You write nothing in a route with `{storeId}`: an interceptor refuses the blocked store, and `StoreBlockTest` attacks every one of them.
- A route that finds the store in another way, such as by its link, and a connection that stays open ask `StoreBlocks`.

When you create an operation:

- Put its route under `/admin`, with `@SensitiveAction`. `AdminAccessTest` attacks it.
- Call `OperationRecord.recordOperation` in the transaction that makes the change. The record takes IDs and values of a list, never a text that someone typed. Not even the owner of the tables can change it.
- What cannot be undone, such as an e-mail, goes out after the commit.
- Add a command to the script, and test it in `AdminScriptTest`.

## Links of the stores

A link belongs to one store forever ([ADR 18](docs/decisions/0018-keep-every-link-of-a-store.md)). When it changes, the old one leads to the same store.

- Anyone finds a store at `/storefront/stores/{slug}`, in the backend. When `profile.slug` is not the link that was asked for, redirect with a 302. A permanent redirect would become a loop if the store returned to the old link.
- A new address at the root of the BFF goes in `StoreSlug.kt`, in `shared/`. `ReservedLinksTest` fails without it.
- The answer of a route that saves what a screen shows has a version, and the request sends it back. An old one gets 409 with `EDIT_CONFLICT`.

## Settings of the stores

A store has hours, a manual pause, delivery and pickup, in `:backend:stores` ([ADR 26](docs/decisions/0026-give-each-setting-of-a-store-its-own-version.md)).

- Hours and delivery have one version each. The pause has none: it is never refused, and it changes no other version. A new setting with its own screen gets its own version, in `stores.settings`.
- `WeeklyHours.kt` tells whether a store is open and when it opens. Its cases are in `domain-examples/store-hours.json`. Clients receive the answer and never calculate it.
- To accept an order, use `StoreOrderRules`, in `:common`, with the instant when the order arrived. It is null when the store does not exist.
- The accepted methods and the Pix account are one more setting, with its own version ([ADR 32](docs/decisions/0032-build-the-pix-code-from-the-current-key-of-the-store.md)). A new store has no method and refuses every order until it chooses one.
- Any change of the Pix account needs a recent password and leaves a row in `stores.pix_changes`, in the same transaction. The application can only add rows, and they only have a part of each key.
- When only part of a route is sensitive, ask `RecentPassword` inside the transaction, after the lock. When the whole route is, use `@SensitiveAction`.
- The Pix key may be the CPF or the phone of the owner. Only the members of the store read it. Classes that carry it do not show it in their text.
- The address of a store may be the home of the owner. It is public only when pickup is on, and never goes to a log.
- Hours and delivery are saved as JSON, by `SettingsDocuments`. A new field needs a default value, because old stores do not have it.
- The sample stores are open all the time, for pickup, so that an order works at any hour. They accept cash and card. A setting that someone changed is kept.

## Orders

An order keeps a copy of everything that was bought, in `:backend:orders`, so changing the menu, the fee or a neighborhood never changes it.

- `PurchaseCopy.kt` makes the copy: names, prices, the units that came free, and the name of the neighborhood of the store. Keep no reference that someone needs to read later, because the product may be deleted.
- The options and the address are saved as JSON, by `OrderDocuments`. A new field needs a default value, because old orders do not have it.
- Prices, fees and names never come from the request. `expectedTotal` is only compared.
- The address is for deliveries. One that comes with a pickup is not saved.
- Every request that creates an order has an `Idempotency-Key`, saved with the order ([ADR 27](docs/decisions/0027-keep-the-idempotency-key-and-a-random-code-in-each-order.md)). The same key and content return the saved order, also when both requests arrive together. A refused order does not use the key.
- The store registers an order that came by phone or chat at `/stores/{storeId}/manual-orders`, with a session. It ignores the hours, the pause and the minimum, keeps every other rule, and starts as `ACCEPTED`. Only the items of the menu are sold.
- `OrderLifecycle` is the only place that changes an order that was saved ([ADR 30](docs/decisions/0030-record-each-change-of-an-order-with-its-account.md)). It locks the order, reads it again, applies the rules of `shared/`, and saves the status, the record in `orders.order_events` and the line of `orders.order_changes` in one transaction. Without that line, the change never reaches the open dashboards.
- Asking for the current status succeeds and records nothing. A change that is not possible anymore gets 409, with `ORDER_CONFLICT`, and a missing reason gets 422.
- The record has the account, and not the name, which comes from `AccountNames` when the order is read. The application can only add records.
- The reason written by the store may have personal data. Only its members read it, and the customer gets the reason of the list.
- The queue writes the final statuses in the query. With parameters, PostgreSQL does not use `orders_open_idx`.
- Anyone with the code follows an order at `/storefront/orders/{trackingCode}`, in the backend. Nothing that the customer or the store typed is in that answer. Outside of the isolation there is only the hash of each code.
- The name, the phone, the address, the notes of the items and the written reason never go to a log.

## Menus

Each store has its own menu, in `:backend:catalog`. A product carries its sizes and groups of options ([ADR 23](docs/decisions/0023-keep-the-options-inside-each-product.md)).

- To price an order, use `StoreMenus.findProducts`, in `:common`. A product that the store does not have is absent.
- Everything that changes a menu calls `MenuRepository.lockMenu` first, inside `inStore`.
- Change the version of a product when something that the editor sends changes. Availability and order do not change it.
- The sizes and groups are saved as JSON, by `OptionsDocument`. A new field needs a default value, because old products do not have it.
- Anyone reads a menu at `/storefront/stores/{storeId}/menu`, in the backend.
- `SampleMenu` and `TemporaryMenuConfig`, in the BFF, sell the same products. The test of the local environment fails when they are different.

## Images

A store sends logos, covers and photos to `/stores/{storeId}/images`. The backend redraws each one as WebP, in up to four widths, and throws the original away ([ADR 15](docs/decisions/0015-redraw-every-image-and-serve-it-by-its-own-id.md)).

- Anyone reads an image at `/images/{imageId}/{width}.webp`, in the BFF. The pages accept images only from their own address, so use the `url` of the answer, and open the local pages at `localhost`, not at `127.0.0.1`.
- Until `bff-panel-config`, only the backend receives an upload. The Swagger of the backend sends one.
- A module that keeps the ID of an image calls `StoreImages.useImages`, in the transaction that saves it. The call refuses the image of another store. An image that nobody declares is removed after 24 hours, by a job that runs every hour.
- Outside the local profile, the backend needs `MENULABS_MEDIA_DIRECTORY`, a folder kept between restarts, and `MENULABS_STOREFRONT_URL`, the address of the storefront. It does not start without them.
- Locally, Docker keeps the images in a volume of its own, and `./gradlew :backend:app:bootRun` in `~/.menulabs/images`.
- Another kind of storage is another implementation of `ImageFiles`.
- Never read an uploaded file outside `ImageProcessor`. A few bytes can take gigabytes or hours.
- For tests, `TestImages.kt` makes photos, fake files and metadata with a location. Do not add real photos to the repository.

## Personal data

Names, e-mails, phones, addresses, passwords and tokens must not reach logs, metrics or traces.

- The log output masks e-mails, phones, CPF numbers and tokens. It cannot recognize names, addresses or passwords, so never log them.
- `println` and `printStackTrace` fail the build, because they bypass the mask.
- When a request starts to carry a new kind of personal data, add it to `PersonalDataLeakTest`.
- The backend and the BFF have their own copies of the mask and of the tracing rules. Change both.

## Adding an area to the CI

1. In `.github/scripts/affected-areas.sh`, map the folder to the areas that depend on it. A path that is not in the map affects everything.
2. Add the case to `.github/scripts/test/affected-areas.test.sh` and run it.
3. Gradle areas in the map are built by `gradle-build`. For any other area, add a job to `.github/workflows/ci.yml` and list it in the `needs` of `ci-ok`.
4. Add the language to `.github/workflows/codeql.yml`, and the package manager to `.github/dependabot.yml`.
