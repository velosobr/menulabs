import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import { describe, test } from 'node:test'
import { priceProduct, priceSoFar } from './product-price.ts'

const read = (name) => JSON.parse(readFileSync(new URL(`../domain-examples/${name}.json`, import.meta.url), 'utf8'))
const { products } = read('catalog')
const { cases } = read('product-price')
const withSortedErrors = ({ errors, ...price }) => ({ ...price, errors: errors?.toSorted((a, b) => a.path.localeCompare(b.path)) })

describe('product price', () => {
  for (const { id, description, input, expected } of cases) {
    test(`${id}: ${description}`, () => {
      const { productId, ...selection } = input
      const result = priceProduct(products.find((product) => product.id === productId), selection)
      assert.deepEqual(withSortedErrors(result), withSortedErrors(expected))
    })
  }

  test('the table has examples', () => assert.ok(cases.length > 0))
})

describe('price so far', () => {
  const find = (id) => products.find((product) => product.id === id)
  const toppings = (...chosen) => chosen.map(([optionId, quantity]) => ({ groupId: 'toppings', optionId, quantity }))

  test('of a complete choice is the price of the product', () => {
    const complete = cases.filter(({ expected }) => 'unitPrice' in expected)
    assert.ok(complete.length > 0)
    for (const { id, input, expected } of complete) assert.equal(priceSoFar(find(input.productId), input), expected.unitPrice, id)
  })

  test('counts what is chosen when something is missing or left over', () => {
    assert.equal(priceSoFar(find('smoothie'), { options: [] }), 1200)
    assert.equal(priceSoFar(find('acai-cup'), { variantId: 'small', options: toppings(['granola', 6]) }), 1500 + 4 * 200)
  })

  test('does not exist without the size', () => assert.equal(priceSoFar(find('acai-cup'), { options: [] }), undefined))
})
