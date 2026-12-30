import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import { describe, test } from 'node:test'
import { priceProduct } from './product-price.ts'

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
