// @vitest-environment node
import { globSync, readFileSync } from 'node:fs'
import { expect, test } from 'vitest'
import { parseAst } from 'vite'

interface Node {
  type: string
  start: number
  [key: string]: unknown
}

const isNode = (value: unknown): value is Node => typeof value === 'object' && value !== null && 'type' in value

const textAttributes = /^(alt|title|placeholder|summary)$|label$|description$|roledescription$|valuetext$|^(help|error|message|hint)$/i
const httpWords = ['Authorization', 'Bearer']
const identifier = /^[A-Z][a-z]+([A-Z][a-z]+)+$|^[A-Z][a-z]+(-[A-Z][a-z]+)+$/

function looksWritten(value: string) {
  if (identifier.test(value) || httpWords.includes(value.trim())) return false
  const words = value.trim().split(/\s+/)
  return /^\P{L}*\p{Lu}\p{Ll}/u.test(value) || /[^\p{ASCII}]/u.test(value) || (words.length >= 3 && words.every((word) => /^\p{Ll}+$/u.test(word)))
}

function writtenTexts(source: string): string[] {
  const found: string[] = []
  const report = (node: Node, value: string) => found.push(`${source.slice(0, node.start).split('\n').length}: ${value.trim()}`)

  function visit(node: Node, inTextAttribute: boolean) {
    if (node.type === 'ImportDeclaration' || node.type === 'BinaryExpression') return
    if (node.type === 'JSXText' && /\p{L}/u.test(String(node.value))) {
      if (String(node.value).trim() !== 'MenuLabs') report(node, String(node.value))
      return
    }
    const value = node.type === 'TemplateElement' ? (node.value as { cooked: string }).cooked : node.value
    const isText = node.type === 'TemplateElement' || (node.type === 'Literal' && typeof value === 'string')
    if (isText && (looksWritten(String(value)) || (inTextAttribute && /\p{L}/u.test(String(value))))) report(node, String(value))

    const attribute = node.type === 'JSXAttribute' ? String((node.name as Node).name) : undefined
    const childInText = attribute === undefined ? inTextAttribute && node.type !== 'MemberExpression' : textAttributes.test(attribute)
    for (const child of Object.values(node)) {
      for (const item of Array.isArray(child) ? child : [child]) if (isNode(item)) visit(item, childInText)
    }
  }

  visit(parseAst(source, { lang: 'tsx' }) as unknown as Node, false)
  return found
}

test.each([
  '<p>Pedidos</p>',
  '<p>{ok ? "Pedidos" : null}</p>',
  '<button aria-label="fechar" />',
  '<TextField label={`nome`} />',
  '<Field help={busy ? "espere" : undefined} />',
  'const message = "Tente de novo"',
  'const message = `Pedido ${number}`',
  'const message = "não"',
  'const message = "tente de novo"',
])('finds the text in %s', (source) => {
  expect(writtenTexts(source)).toHaveLength(1)
})

test.each([
  '<p className="flex items-center gap-2">{texts.orders.title}</p>',
  '<input type="email" autoComplete="current-password" />',
  'if (event.key === "Escape") close()',
  'headers.get("Retry-After")',
  'headers.set("Authorization", `Bearer ${token}`)',
  'const code = "SERVICE_UNAVAILABLE"',
])('accepts %s', (source) => {
  expect(writtenTexts(source)).toEqual([])
})

const files = globSync('src/**/*.{ts,tsx}').filter(
  (file) => !/^src\/(core\/texts|core\/api\/generated|mocks)\/|\.test\.|\.gen\.ts$|testSetup/.test(file),
)

test('every text of the dashboard is in src/core/texts', () => {
  expect(files.length).toBeGreaterThan(10)
  expect(files.flatMap((file) => writtenTexts(readFileSync(file, 'utf8')).map((text) => `${file}:${text}`))).toEqual([])
})
