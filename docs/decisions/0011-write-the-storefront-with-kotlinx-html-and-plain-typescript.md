---
status: "accepted, changed in part by ADR 0013"
date: 2026-12-30
deciders: Lino Veloso
---

# Write the storefront with kotlinx.html and plain TypeScript

## Context and Problem Statement

[ADR 4](0004-render-the-storefront-in-the-bff-with-typescript-in-the-browser.md) decided that the BFF renders the HTML of the store pages and that TypeScript runs in the browser. It did not say what writes the HTML, whether the browser needs a UI library, or how the two parts are built together. Store names, products and colors come from store owners, so the pages show text that nobody reviewed.

## Decision Drivers

- The page must be usable within 3 seconds on a mid-range Android over 4G (NF-01).
- Text written by a store must never become markup.
- A customer whose script is late or blocked must still see the menu.
- Agents write most of the code, so mistakes should fail in the build and not on the page.
- One person maintains the project, so there should be few tools and few languages.

## Considered Options

- kotlinx.html in the BFF, and plain TypeScript in the browser
- kotlinx.html in the BFF, and Preact in the browser
- A template engine in the BFF, Thymeleaf or JTE, and plain TypeScript in the browser

## Decision Outcome

Chosen option: "kotlinx.html in the BFF, and plain TypeScript in the browser", because components are Kotlin functions checked by the compiler, every text is escaped by default, and the browser only receives code that improves a page that is already complete.

**HTML first.** Everything that the customer reads or follows is in the HTML. Scripts improve what exists and contain no interface text.

**Limits.** The scripts of a page have at most 30 KB compressed, and the styles 15 KB. The animation is downloaded separately and has its own limit, decided with its technology.

**Build.** `storefront/` holds styles, icons and TypeScript. esbuild gives each file a name that changes with its content. The build of the BFF runs it and packs the result, which is not versioned.

**Rules in TypeScript.** The storefront and the web dashboard need the same price and color previews. They will share one source package, `rules-ts/`, tested with `domain-examples/`. The first chunk that needs a rule in the browser creates it.

### Consequences

- Good, because the page has no rendering step in the browser, and nothing to wait for.
- Good, because a component used in the wrong way does not compile.
- Good, because the storefront sends no library to the browser.
- Bad, because building the BFF now needs Node. The Docker image has its own Node step, so running the project does not.
- Bad, because interactive parts update the page by hand, which gets harder as they grow.
- Bad, because designers cannot edit HTML files, only Kotlin.
- Bad, because kotlinx.html is still below version 1.0.

### Confirmation

- An architecture test refuses unescaped HTML outside the block with the colors of the store.
- CI opens the real pages in Chrome, also without JavaScript and with hostile text in the name of the store.
- CI fails above the size limits, or when a page takes more than 3 seconds on simulated 4G.
- NF-01 is measured on a real phone in `site-assembly-prototype`.

## Pros and Cons of the Options

### kotlinx.html in the BFF, and plain TypeScript in the browser

- Good, because it adds one small dependency to the BFF and none to the browser.
- Bad, because there is no help to keep the state and the page in agreement.

### kotlinx.html in the BFF, and Preact in the browser

- Good, because complex screens, such as the product builder, are easier to write.
- Bad, because the same markup would be described in Kotlin and in TypeScript.
- Bad, because the library uses part of the limit even on pages with little interaction.

### A template engine in the BFF, and plain TypeScript in the browser

- Good, because the files look like HTML.
- Bad, because Thymeleaf only finds a wrong name when the page is opened.
- Bad, because JTE needs one more build plugin and one more language.

## More Information

- Related: [0002](0002-put-a-single-bff-in-front-of-the-backend.md), [0004](0004-render-the-storefront-in-the-bff-with-typescript-in-the-browser.md).
- Revisit if `site-assembly` or `site-checkout` become hard to maintain without a library. Preact fits the limit.
