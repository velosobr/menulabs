---
status: "accepted, changed in part by ADR 0013"
date: 2026-12-25
deciders: Lino Veloso
---

# Render the storefront in the BFF with TypeScript in the browser

## Context and Problem Statement

Customers open a store link from WhatsApp, often on a mid-range Android phone over 4G. The page must open quickly, and the link preview must show the store name and logo, which requires store-specific metadata in the HTML. The storefront also needs a product builder, a cart and a checkout. The builder has two modes: a conventional one, where customers simply pick items and options, and an animated one. Each store owner decides in the dashboard settings whether the animation is on. It is on by default for new stores. What should generate the HTML, and what should run in the browser?

## Decision Drivers

- The storefront must be usable within 3 seconds on a mid-range Android over 4G (NF-01).
- Link previews need store-specific HTML from the server (WPP-04).
- AI agents write most of the code, so widely used technologies reduce mistakes and are easier to verify.
- The animated builder is optional for every store and every type of product, so the storefront must be complete without it (CAR-08).
- Keep the number of applications to operate small.
- The server always recalculates totals, so client-side rules are only a preview (PED-02).

## Considered Options

- HTML rendered in Kotlin by the BFF, with TypeScript in the browser
- HTML rendered in Kotlin by the BFF, with Kotlin/JS in the browser
- React with its own rendering server
- Kotlin web frameworks: Kobweb or Kilua

## Decision Outcome

Chosen option: "HTML rendered in Kotlin by the BFF, with TypeScript in the browser", because it delivers store-specific HTML without another application and uses the web's most common tooling for the interactive parts.

This replaces an earlier choice of Kotlin/JS made during planning. Its main benefit was sharing cart rules, which matters less because the server recalculates every total.

### Consequences

- Good, because link previews and first content do not depend on JavaScript.
- Good, because the animation can use standard web technologies with plenty of references.
- Good, because the storefront adds no application to deploy.
- Good, because the animation can be a separate script that stores with it turned off never download.
- Bad, because both builder modes must be designed, built and tested.
- Bad, because option group and cart preview rules exist in both Kotlin and TypeScript and can diverge.
- Bad, because the storefront uses two languages, and some markup may be needed on both sides.
- Bad, because the storefront demonstrates less Kotlin Multiplatform. The dashboard app covers that goal.

### Confirmation

- Kotlin and TypeScript run the same table of examples from the `domain-rules` chunk in CI.
- NF-01 is measured on a real phone during M0 and again in the published environment.
- The same product, built with the animation on and off, produces the same options and price.
- With the animation off, a test checks that the animation script is not requested.
- A test checks the link preview metadata in the HTML before any JavaScript runs.

## Pros and Cons of the Options

### HTML rendered in Kotlin by the BFF, with TypeScript in the browser

- Good, because no Kotlin runtime is sent to the browser.
- Good, because the language is the same as the web dashboard.
- Bad, because preview rules are written twice.

### HTML rendered in Kotlin by the BFF, with Kotlin/JS in the browser

- Good, because it reuses the shared Kotlin rules.
- Bad, because there are few public examples for browser UI and animation, which makes AI-generated code less reliable.
- Bad, because parts of the Kotlin standard library add to the download.

### React with its own rendering server

- Good, because it has a large ecosystem and strong AI support.
- Good, because components could be shared with the web dashboard.
- Bad, because it adds another application to deploy and monitor.
- Bad, because it usually sends more JavaScript than the page needs.

### Kotlin web frameworks: Kobweb or Kilua

- Good, because the UI is written in a declarative style close to Compose.
- Bad, because Kobweb exports static pages, and store pages are dynamic.
- Bad, because Kilua was still at version 0.0.x and replaces the rendered content when it starts in the browser.

## More Information

- [Kobweb and link previews on dynamic routes](https://slack-chats.kotlinlang.org/t/33293523/how-can-show-preview-images-when-sharing-links-of-own-websit)
- [Kilua README](https://github.com/rjaros/kilua/blob/main/README.md)
- Related: [0002](0002-put-a-single-bff-in-front-of-the-backend.md), [0003](0003-build-the-dashboard-with-react-and-compose.md).
- The animation technology is decided in the `site-assembly-prototype` chunk.
- Revisit if duplicated markup between server and browser becomes a regular source of bugs.
