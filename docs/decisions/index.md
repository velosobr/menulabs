# Architectural Decision Log

This is the index of Architectural Decision Records (ADRs) for MenuLabs, kept in the
[MADR](https://adr.github.io/madr/) format. Each row links to one decision record. New decisions are
appended with the next incrementing ID; accepted records are an immutable historical log. A changed
decision is captured as a new ADR that supersedes the old one.

| ID   | Title | Status | Date |
| ---- | ----- | ------ | ---- |
| 0001 | [Use a modular monolith for the backend](0001-use-a-modular-monolith-for-the-backend.md) | accepted | 2026-12-24 |
| 0002 | [Put a single BFF in front of the backend](0002-put-a-single-bff-in-front-of-the-backend.md) | accepted | 2026-12-24 |
| 0003 | [Build the dashboard with React for web and Compose Multiplatform for apps](0003-build-the-dashboard-with-react-and-compose.md) | accepted | 2026-12-24 |
| 0004 | [Render the storefront in the BFF with TypeScript in the browser](0004-render-the-storefront-in-the-bff-with-typescript-in-the-browser.md) | accepted, changed in part by [0013](0013-postpone-the-animated-assembly-to-m3.md) | 2026-12-25 |
| 0005 | [Use a single Gradle build for the monorepo](0005-use-a-single-gradle-build-for-the-monorepo.md) | accepted | 2026-12-25 |
| 0006 | [Write the client API contract first and only add to it](0006-write-the-client-api-contract-first-and-only-add-to-it.md) | accepted | 2026-12-26 |
| 0007 | [Build the app only when the Android SDK is present](0007-build-the-app-only-when-the-android-sdk-is-present.md) | accepted | 2026-12-26 |
| 0008 | [Isolate stores with row level security](0008-isolate-stores-with-row-level-security.md) | accepted | 2026-12-30 |
| 0009 | [Send order changes with server-sent events and recover them with a cursor](0009-send-order-changes-with-server-sent-events.md) | accepted | 2026-12-30 |
| 0010 | [Keep one backend stream for each dashboard](0010-keep-one-backend-stream-for-each-dashboard.md) | accepted | 2026-12-30 |
| 0011 | [Write the storefront with kotlinx.html and plain TypeScript](0011-write-the-storefront-with-kotlinx-html-and-plain-typescript.md) | accepted, changed in part by [0013](0013-postpone-the-animated-assembly-to-m3.md) | 2026-12-30 |
| 0012 | [Sign in with short access tokens and rotating refresh tokens](0012-sign-in-with-short-access-tokens-and-rotating-refresh-tokens.md) | accepted | 2026-12-30 |
| 0013 | [Postpone the animated assembly to M3](0013-postpone-the-animated-assembly-to-m3.md) | accepted | 2026-12-30 |
| 0014 | [Follow orders in the app only while it is visible](0014-follow-orders-in-the-app-only-while-it-is-visible.md) | accepted | 2026-12-30 |
| 0015 | [Redraw every uploaded image and serve it by its own ID](0015-redraw-every-image-and-serve-it-by-its-own-id.md) | accepted | 2026-12-31 |
| 0016 | [Write the web dashboard components on native elements](0016-write-the-dashboard-components-on-native-elements.md) | accepted | 2026-12-30 |
| 0017 | [Keep the web session in memory and in an HttpOnly cookie](0017-keep-the-web-session-in-memory-and-an-http-only-cookie.md) | accepted | 2026-12-31 |
| 0018 | [Keep every link that a store has used](0018-keep-every-link-of-a-store.md) | accepted | 2026-12-31 |
| 0019 | [Let the Origin header choose how a session travels](0019-let-the-origin-header-choose-how-a-session-travels.md) | accepted | 2026-12-31 |
| 0020 | [Count requests in the memory of the BFF](0020-count-requests-in-the-memory-of-the-bff.md) | accepted | 2026-12-31 |
| 0021 | [Recover access with links sent in the background](0021-recover-access-with-links-sent-in-the-background.md) | accepted | 2026-12-31 |
| 0022 | [Keep the app session in the protected storage of each system](0022-keep-the-app-session-in-the-protected-storage-of-each-system.md) | accepted | 2026-12-31 |
| 0023 | [Keep the options inside each product](0023-keep-the-options-inside-each-product.md) | accepted | 2026-12-31 |
| 0024 | [Ring in the app until each order is opened on that device](0024-ring-in-the-app-until-each-order-is-opened.md) | accepted | 2026-12-31 |
| 0025 | [Operate the platform with recorded operations](0025-operate-the-platform-with-recorded-operations.md) | accepted | 2026-12-31 |
| 0026 | [Give each setting of a store its own version](0026-give-each-setting-of-a-store-its-own-version.md) | accepted | 2026-12-31 |
| 0027 | [Keep the idempotency key and a random code in each order](0027-keep-the-idempotency-key-and-a-random-code-in-each-order.md) | accepted | 2027-01-01 |
| 0029 | [Ask the server before saying that a change failed](0029-ask-the-server-before-saying-that-a-change-failed.md) | accepted | 2027-01-01 |
| 0030 | [Record each change of an order with the account that made it](0030-record-each-change-of-an-order-with-its-account.md) | accepted | 2027-01-01 |
| 0031 | [Read the store and the menu again every minute](0031-read-the-store-and-the-menu-again-every-minute.md) | accepted | 2027-01-02 |
| 0032 | [Build the Pix code from the current key of the store](0032-build-the-pix-code-from-the-current-key-of-the-store.md) | accepted | 2027-01-02 |

The first 14 decisions were compared with the code and with measurements at the end of M0. See the
[review](m0-review.md).
