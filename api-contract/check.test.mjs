import assert from 'node:assert/strict'
import { readFileSync, readdirSync } from 'node:fs'
import { test } from 'node:test'

const read = path => JSON.parse(readFileSync(new URL(path, import.meta.url)))
const domainFolder = '../domain-examples/'
const domain = name => read(`${domainFolder}${name}.json`)
const example = name => read(`examples/${name}.json`).value
const contract = read('dist/openapi.json')

const errorCodesIn = value => {
  if (value === null || typeof value !== 'object') return []
  const own = Array.isArray(value.errors) ? value.errors.map(error => error.code) : []
  return [...own, ...Object.values(value).flatMap(errorCodesIn)]
}

test('every domain error has a code in the contract', () => {
  const files = readdirSync(new URL(domainFolder, import.meta.url)).filter(name => name.endsWith('.json'))
  const known = contract.components.schemas.ErrorCode.enum
  const used = files.flatMap(name => errorCodesIn(read(domainFolder + name)))
  assert.ok(used.length > 0)
  assert.deepEqual(used.filter(code => !known.includes(code)), [])
})

const withoutPresentation = ({ id, name, available, price, variants, groups }) => ({
  id,
  name,
  available,
  ...(price === null ? { variants } : { price }),
  groups: groups.map(({ assemblyRole, options, ...group }) => ({
    ...group,
    options: options.map(({ drawing, ...option }) => option),
  })),
})
const byId = (a, b) => a.id.localeCompare(b.id)

const menus = { 'storefront-open': storefront => storefront.menu, menu: menu => menu }
for (const [name, menuOf] of Object.entries(menus)) {
  test(`the menu of ${name} is the catalog of the domain examples`, () => {
    const products = menuOf(example(name)).categories.flatMap(category => category.products)
    assert.deepEqual(products.map(withoutPresentation).sort(byId), domain('catalog').products.sort(byId))
  })
}

for (const [name, menuOf] of Object.entries(menus)) {
  test(`each category of ${name} has at most one featured product`, () => {
    const featured = menuOf(example(name)).categories.map(({ products }) => products.filter(product => product.featured).length)
    assert.equal(Math.max(...featured), 1)
  })
}

const orders = [
  ['delivery-with-fixed-fee', 'place-order-request-delivery', 'tracked-order-pix'],
  ['delivery-with-fixed-fee', 'place-order-request-delivery', 'order-accepted'],
  ['pickup-below-minimum', 'create-manual-order-request', 'order-manual'],
]
for (const [id, requestName, responseName] of orders) {
  test(`${requestName} and ${responseName} follow the case ${id}`, () => {
    const { input, expected } = domain('order-total').cases.find(entry => entry.id === id)
    const request = example(requestName)
    const response = example(responseName)
    assert.deepEqual(request.items, input.items)
    assert.equal(request.expectedTotal, expected.total)
    assert.deepEqual(response.items.map(({ unitPrice, total }) => ({ unitPrice, total })), expected.items)
    for (const field of ['subtotal', 'deliveryFee', 'total']) assert.equal(response[field], expected[field])
  })
}
