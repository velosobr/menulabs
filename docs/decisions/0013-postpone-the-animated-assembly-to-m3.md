---
status: "accepted"
date: 2026-12-30
deciders: Lino Veloso
---

# Postpone the animated assembly to M3

## Context and Problem Statement

The storefront was going to have an optional animated assembly from the pilot, starting with a cup of açaí whose toppings fall into place ([0004](0004-render-the-storefront-in-the-bff-with-typescript-in-the-browser.md)). A prototype was built to choose the technology. It moved well and weighed little, but its flat drawing looked dated, and a better one raised a bigger question: every ingredient needs a drawing. What should happen with an ingredient that has none, and with pizzas and burgers, whose combinations have no end?

## Decision Drivers

- MenuLabs serves any food business, not only the first pilot store.
- Store owners create their own products and options, with any name.
- The pilot needs orders, payments and tracking before it needs decoration.
- One person maintains the project.
- The storefront must be usable within 3 seconds on a mid-range Android over 4G (NF-01).

## Considered Options

- Postpone it to M3, and ship only the simple assembly
- Ship it in the pilot only for the cup of açaí
- Ship it in the pilot with generic shapes, such as slices and grains, in a color chosen by the store

## Decision Outcome

Chosen option: "Postpone it to M3, and ship only the simple assembly", because the simple assembly already serves every store, and no option answers the two questions for all of them.

CAR-04, CAR-07 and CAR-08 move to M3, in the `site-assembly-animated` chunk. It does not start before these questions have an answer:

1. What appears when an ingredient has no drawing?
2. How do pizzas, burgers and other endless combinations work without modeling everything by hand?

### Consequences

- Good, because the pilot has less to build, to test and to explain to store owners.
- Good, because no store sees a feature made for the business of another one.
- Good, because every page is lighter and has a single way to choose.
- Bad, because the project loses a visible difference from other delivery systems until M3.
- Bad, because the contract keeps fields that nobody uses. Removing them would break its rule of only adding ([0006](0006-write-the-client-api-contract-first-and-only-add-to-it.md)). Until M3, `assemblyAnimationEnabled` is always `false`, and `assemblyTemplate`, `assemblyRole` and `drawing` are always `null`.

### Confirmation

- No page of the storefront requests an animation.
- The simple assembly is tested with the examples of `domain-examples/`.
- NF-01 is measured on a real phone in `m0-gate`, without animation.

## Pros and Cons of the Options

### Ship it in the pilot only for the cup of açaí

- Good, because the cup was almost ready.
- Bad, because the product would be designed around one kind of store.
- Bad, because an option without a drawing would be charged and not appear in the cup.

### Ship it in the pilot with generic shapes

- Good, because any ingredient has some shape and color.
- Bad, because a flat shape was refused for looking dated, and a pizza of colored circles says little about its flavor.

## More Information

What the study found, for whoever takes it up again. These numbers come from Chrome on a computer and from simulated 4G. Nothing was measured on a real phone.

| Way to draw | Weight | Result |
|---|---|---|
| Flat SVG | 1 KB | Refused by the maintainer: it looked dated |
| SVG with gradients and shadows | 2 KB | Better, still a drawing |
| Images rendered in 3D, moved by the browser | 44 KB for five ingredients | The preferred style |
| Rive | [222 to 648 KB](https://rive.app/docs/runtimes/runtime-sizes.md) for the player alone | Not tried: heavier than the whole page |

- The movement needs no library: the Web Animations API was enough, and a tap during the movement never waited.
- SVG and Canvas lost no frame, also with 30 toppings.
- On a phone, the cup must stay in sight, or it scrolls away before the customer reaches the toppings.
- The contract describes a drawing by shape and color, which does not fit images rendered in 3D. It would need the name of an ingredient of a library.
- The flat version is in [pull request 78](https://github.com/velosobr/menulabs/pull/78), closed without merging.
- This changes what [0004](0004-render-the-storefront-in-the-bff-with-typescript-in-the-browser.md) and [0011](0011-write-the-storefront-with-kotlinx-html-and-plain-typescript.md) say about the animation. The rest of both is still valid.
