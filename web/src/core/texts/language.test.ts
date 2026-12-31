import { expect, test } from 'vitest'
import { chooseLanguage, defaultLanguage, languages } from './language'

test.each([
  [['en-US', 'pt-BR'], 'en'],
  [['pt-PT'], 'pt-BR'],
  [['es-MX', 'es'], 'es'],
  [['fr'], 'pt-BR'],
  [[], 'pt-BR'],
])('a browser in %s shows %s', (preferred, expected) => {
  expect(chooseLanguage(preferred, ['pt-BR', 'en', 'es'])).toBe(expected)
})

function missingValues(reference: object, translation: object, path = ''): string[] {
  return Object.entries(reference).flatMap(([key, value]) => {
    const other: unknown = translation[key as keyof typeof translation]
    if (typeof value === 'function') return typeof other === 'function' && other.length === value.length ? [] : [path + key]
    return typeof value === 'object' ? missingValues(value, other as object, `${path}${key}.`) : []
  })
}

test('a translation that drops a value is found', () => {
  const reference = { orders: { number: (value: string) => value, title: 'Pedidos' } }
  expect(missingValues(reference, { orders: { number: () => 'Order', title: 'Orders' } })).toEqual(['orders.number'])
})

test.each(Object.entries(languages))('%s uses every value of the default language', (_, translation) => {
  expect(missingValues(languages[defaultLanguage]!, translation)).toEqual([])
})
