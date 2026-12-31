// @vitest-environment node
import { globSync, readFileSync } from 'node:fs'
import { expect, test } from 'vitest'

const sections = globSync('catalog/sections/*.tsx').map((file) => readFileSync(file, 'utf8')).join('\n')

const files = globSync('src/core/ui/*.tsx').filter((file) => !file.includes('.test.'))
const sources = files.map((file) => readFileSync(file, 'utf8')).join('\n')

const components = files
  .flatMap((file) => [...readFileSync(file, 'utf8').matchAll(/^export function ([A-Z]\w*)/gm)].map(([, name]) => name!))

test('the catalog shows every common component, alone or inside another', () => {
  expect(components.length).toBeGreaterThan(3)
  expect(components.filter((name) => !new RegExp(`<${name}\\b`).test(sections + sources))).toEqual([])
})
