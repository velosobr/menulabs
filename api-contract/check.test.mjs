import assert from 'node:assert/strict'
import { readFileSync, readdirSync } from 'node:fs'
import { test } from 'node:test'

const read = path => JSON.parse(readFileSync(new URL(path, import.meta.url)))
const domainFolder = '../domain-examples/'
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
