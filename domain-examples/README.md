# Domain examples

Inputs and expected results of the MenuLabs domain rules. The Kotlin and TypeScript implementations run the same cases as tests, so they always agree. The rules are described in [docs/domain/rules.md](../docs/domain/rules.md), in Portuguese.

The menu, prices and hours are **illustrative**. They are not the real data of any store.

| File | Input | Expected |
|---|---|---|
| `catalog.json` | Products used by the cases below, found by `productId` | |
| `product-price.json` | A selection of variant and options | Unit price and the charge of each group, or errors |
| `order-total.json` | Store settings, items, fulfillment and payment | Item totals, subtotal, fee, total and change, or errors |
| `order-next-states.json` | Order state and fulfillment | Every state the order can go to |
| `order-transitions.json` | One requested change, with payment and reason | `CHANGED`, `UNCHANGED` or errors |
| `payment-next-states.json` | Payment state and order state | Every state the payment can go to, and whether a refund is due |
| `store-hours.json` | Weekly hours, time zone, pause and an instant | Open, or the reason and the next opening |
| `store-hours-validation.json` | Weekly hours | Whether the hours are valid |
| `store-brand.json` | Store color and page surfaces | Accessible colors for buttons, text and selection, or errors |
| `store-monogram.json` | Store name | Initials shown when there is no logo |

## Format

Each file has a `schemaVersion` and a list of `cases` with a unique `id`, a `description`, an `input` and the `expected` result.

- **Money:** integers in the minor unit of the currency. `1500` is R$ 15,00.
- **Instants:** ISO 8601 in UTC. Hours of the store are local times in its IANA `timeZone`.
- **Hours:** the start is included and the end is excluded. An end less than or equal to the start is on the next day.
- **Product:** has `price`, or `variants` with a price each. `groupOverrides` replaces `min`, `max` or `includedQuantity` of a group for that variant.
- **Selection:** entries of the same option are added together.
- **`delivery`:** `null` when the store does not deliver.
- **`paymentTiming`:** `UPFRONT` for payment before the preparation, `ON_HANDOVER` for payment on delivery or pickup.
- **Colors:** `#RRGGBB`, with uppercase letters in the results. `brandColor` is `null` when the store has not chosen one.
- **`surfaces`:** the page backgrounds of each theme. Every result reaches the required contrast on all of them.
- **`buttonBorder`:** `null` when the button does not need a border.
- **`monogram`:** `null` when the name has no letter or digit.
- **Errors:** `code`, `path` of the field in the input and optional `params`. Their order does not matter.

`expectedTotal` in the input is the total the customer saw. It is only compared, never used in the calculation.
