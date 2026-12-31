import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import { describe, test } from 'node:test'
import { amountsOf, priceOrder } from './order-price.ts'

const read = (name) => JSON.parse(readFileSync(new URL(`../domain-examples/${name}.json`, import.meta.url), 'utf8'))
const { products } = read('catalog')
const { cases } = read('order-total')
const find = (id) => products.find((product) => product.id === id)
const inOrder = (errors) => errors?.toSorted((a, b) => a.path.localeCompare(b.path) || a.code.localeCompare(b.code))
const inputOf = (name) => {
  const { store, ...draft } = cases.find(({ id }) => id === name).input
  return [draft, store, find]
}

describe('order total', () => {
  for (const { id, description, input, expected } of cases) {
    test(`${id}: ${description}`, () => {
      const { store, ...draft } = input
      const { errors, items, ...amounts } = priceOrder(draft, store, find)
      const result = errors ? { errors: inOrder(errors) } : { items: items.map(({ unitPrice, total }) => ({ unitPrice, total })), ...amounts }
      assert.deepEqual(result, expected.errors ? { errors: inOrder(expected.errors) } : expected)
    })
  }

  test('the table has examples', () => assert.ok(cases.length > 0))
})

describe('amounts', () => {
  test('of an accepted order are the ones of its price', () => {
    const accepted = cases.filter(({ expected }) => !expected.errors)
    assert.ok(accepted.length > 0)
    for (const { id, expected } of accepted) {
      const { items, ...amounts } = amountsOf(...inputOf(id))
      const { items: expectedItems, change: _, ...expectedAmounts } = expected
      assert.deepEqual([items.map(({ total }) => total), amounts], [expectedItems.map(({ total }) => total), expectedAmounts], id)
    }
  })

  test('exist below the minimum', () => {
    const { subtotal, deliveryFee, total } = amountsOf(...inputOf('below-minimum'))
    assert.deepEqual([subtotal, deliveryFee, total], [1600, 500, 2100])
  })

  test('do not exist when an item or the delivery is invalid', () => {
    for (const name of ['errors-in-two-items', 'quantity-limits', 'neighborhood-not-served', 'delivery-disabled']) assert.equal(amountsOf(...inputOf(name)), undefined, name)
  })
})
