import assert from 'node:assert/strict'
import { test } from 'node:test'
import { parseMoney } from './src/money.ts'

test('an amount is read as people write it', () => {
  const written = { 100: 10000, '100,00': 10000, '100.00': 10000, '100,5': 10050, 'R$ 100': 10000, 'R$\u00a01.000,00': 100000, '1.000': 100000, '1.234.567,89': 123456789, 0: 0 }
  for (const [text, expected] of Object.entries(written)) assert.equal(parseMoney(text, 'BRL'), expected, text)
})

test('what is not an amount is refused', () => {
  for (const text of ['', 'cem', '-5', '1,234,5,6', '10 20', '9999999999']) assert.equal(parseMoney(text, 'BRL'), undefined, text)
})

test('a currency without cents has no fraction', () => {
  assert.equal(parseMoney('1.500', 'JPY'), 1500)
  assert.equal(parseMoney('15,50', 'JPY'), undefined)
})
