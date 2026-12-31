---
status: "accepted"
date: 2026-12-30
deciders: Lino Veloso
---

# Write the web dashboard components on native elements

## Context and Problem Statement

Twelve chunks will build the screens of the web dashboard on common components, which must work with a keyboard, a screen reader and a phone (NF-04). Accessible component libraries for React exist, and browsers now bring many of the same behaviors. Does the dashboard use a library, or write its own components?

## Decision Drivers

- The components must pass WCAG 2.2 AA.
- The scripts of the dashboard have at most 160 KB compressed, and 131 KB are already used before the first real screen.
- The published page only accepts styles from its own files, with no inline `<style>`.
- One person maintains the project.
- The approved design defines the look, so a library would only bring behavior.

## Considered Options

- Our own components on native elements
- React Aria Components
- Base UI
- Radix UI

## Decision Outcome

Chosen option: "Our own components on native elements", because every control in the approved screens has a native element that already handles focus, keyboard and screen readers.

| The screens need | Native element |
|---|---|
| Dialog and sheet, with focus inside and Esc to close | `<dialog>` with `showModal()` |
| List of options | `<select>` |
| One or many choices, switch | `<input type="radio">` and `<input type="checkbox">` |
| Time and date | `<input type="time">` and `<input type="date">` |

The components that these screens would use were measured on 2026-12-30, bundled without React:

| Library | Compressed size | Fits in the 29 KB left |
|---|---|---|
| Radix UI 1.10.1 | 48 KB | No |
| React Aria Components 1.23.0 | 69 KB | No |
| Base UI 1.10.0 | 76 KB | No |

### Consequences

- Good, because the dashboard downloads no component library and has none to update.
- Good, because the phone shows its own time picker and list of options, which people already know.
- Good, because nothing injects styles, so the security policy stays strict.
- Bad, because the open list, clock and calendar follow the browser and not the design.
- Bad, because the project answers for the accessibility of what it writes.

### Confirmation

- CI opens every component in Chrome, in both themes, on a phone and on a computer. It checks names, contrast, keyboard, visible focus, touch area, enlarged text and page width.
- These checks have their own tests, with pages that are wrong on purpose.
- CI fails when a common component is missing from the catalog.

## Pros and Cons of the Options

### React Aria Components

- Good, because it is the most complete for screen readers, with tests on real devices.
- Bad, because it is larger than the space left.
- Bad, because it creates `<style>` elements, which the security policy blocks without extra work.

### Base UI

- Good, because it covers the same controls with a small API.
- Bad, because it is the largest of the three and also creates `<style>` elements.

### Radix UI

- Good, because it is the smallest of the three.
- Bad, because it still does not fit, and most of what the screens need from it is native today.

## More Information

- Related: [0003](0003-build-the-dashboard-with-react-and-compose.md).
- Revisit when a screen needs something with no native element, such as a list with search. Then add a library only for that component.
