# Review of the decisions at the end of M0

On 2026-12-31, the `m0-gate` chunk compared the first 14 decisions with the code and with what was
measured. None of them was reversed, so there is no new ADR. The architecture is approved for wave 8.

## What was measured

| Goal | Measured | Limit |
|---|---|---|
| NF-01, on a POCO X7 Pro with Android 16 and Chrome 159, simulated 4G | Store 1504 ms, product 1492 ms, order 1500 ms | 3000 ms |
| NF-01, on the same phone with the processor 4 times slower | 1552, 1540 and 1520 ms | 3000 ms |
| NF-02, from the tap of the customer to the screen of the app, in CI | Slowest of 12 orders 162 ms, typical 113 ms | 5000 ms |
| NF-03, orders sent while the app had no network | All of them appeared once | None lost |

The pages had no photos, and the 4G was simulated by Chrome.

## Result of each decision

| ADR | Result |
|---|---|
| [0001](0001-use-a-modular-monolith-for-the-backend.md) | Confirmed. The business modules only depend on `common`. |
| [0002](0002-put-a-single-bff-in-front-of-the-backend.md) | Confirmed. The extra hop fits in NF-02 with a wide margin. |
| [0003](0003-build-the-dashboard-with-react-and-compose.md) | Confirmed for the app, which also compiles for iOS in CI. The web dashboard has no screen to judge yet. |
| [0004](0004-render-the-storefront-in-the-bff-with-typescript-in-the-browser.md) | Confirmed, except for the animation, changed by [0013](0013-postpone-the-animated-assembly-to-m3.md). The link preview is still to be built, in `site-menu`. |
| [0005](0005-use-a-single-gradle-build-for-the-monorepo.md) | Confirmed. The pull requests did not record the IDE sync time. Configuring the whole build takes less than 3 seconds on the computer of the maintainer, so the limit of one minute is not at risk. |
| [0006](0006-write-the-client-api-contract-first-and-only-add-to-it.md) | Confirmed. The app already handles `APP_UPDATE_REQUIRED`, but nothing sends it. This is now in `bff-panel-operations`, and version `1.0.0` of the contract in `pilot-readiness`. |
| [0007](0007-build-the-app-only-when-the-android-sdk-is-present.md) | Confirmed. |
| [0008](0008-isolate-stores-with-row-level-security.md) | Confirmed. With the queues of two stores open, each order appeared only in its own. |
| [0009](0009-send-order-changes-with-server-sent-events.md) | Confirmed. With the signal turned off on purpose, reading every 3 seconds still delivered each order in less than 5 seconds. |
| [0010](0010-keep-one-backend-stream-for-each-dashboard.md) | Confirmed by the same measurements. |
| [0011](0011-write-the-storefront-with-kotlinx-html-and-plain-typescript.md) | Confirmed, except for the limit of the animation, changed by [0013](0013-postpone-the-animated-assembly-to-m3.md). The phone was measured in `m0-gate`, not in `site-assembly-prototype`. |
| [0012](0012-sign-in-with-short-access-tokens-and-rotating-refresh-tokens.md) | Confirmed in the backend. The clients start to use it in `bff-auth`, `app-auth` and `web-auth`. |
| [0013](0013-postpone-the-animated-assembly-to-m3.md) | Confirmed. No page asks for an animation, and the phone was measured without it. |
| [0014](0014-follow-orders-in-the-app-only-while-it-is-visible.md) | Confirmed for a lost network. The sound alert is still decided in `app-order-queue`. |

## Goals

NF-01 stays at 3 seconds and NF-02 at 5 seconds. They are promises to customers and stores, and a
fast result on a local network without photos does not justify a stricter one. What changed:

- The way of measuring is now part of both goals in `PRD.md`.
- The test of the whole path also fails when the typical order takes more than 1 second. This is a
  limit of the test, not a promise. It finds a broken signal, which reading every 3 seconds would hide.
- NF-01 is measured again with photos, in `site-menu`, `site-assembly` and `release-e2e`, and on the
  published environment, in `pilot-readiness`.
