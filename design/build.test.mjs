import assert from 'node:assert/strict'
import { spawnSync } from 'node:child_process'
import { copyFileSync, mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { test } from 'node:test'
import { fileURLToPath } from 'node:url'
import { toCss } from './build.mjs'

const directory = fileURLToPath(new URL('.', import.meta.url))
const tokens = JSON.parse(readFileSync(join(directory, 'menulabs.tokens.json'), 'utf8'))

const color = (hex) => ({
  $type: 'color',
  $value: {
    colorSpace: 'srgb',
    components: [1, 3, 5].map((start) => Number((parseInt(hex.slice(start, start + 2), 16) / 255).toFixed(4))),
    hex,
  },
})

test('writes each token as a CSS variable', () => {
  const css = toCss({
    color: { action: { background: color('#1d3fa6') } },
    space: { $type: 'dimension', small: { $value: { value: 8, unit: 'px' } } },
    text: { $type: 'dimension', body: { size: { $value: { value: 1, unit: 'rem' } } } },
    motion: {
      fast: { $type: 'duration', $value: { value: 120, unit: 'ms' } },
      easing: { $type: 'cubicBezier', $value: [0.2, 0.8, 0.2, 1] },
    },
    font: {
      family: { $type: 'fontFamily', $value: ['system-ui', 'Segoe UI', 'sans-serif'] },
      bold: { $type: 'fontWeight', $value: 700 },
    },
  })

  assert.deepEqual(css.match(/--.*;/g), [
    '--ml-color-action-background: #1d3fa6;',
    '--ml-space-small: 8px;',
    '--ml-text-body-size: 1rem;',
    '--ml-motion-fast: 120ms;',
    '--ml-motion-easing: cubic-bezier(0.2, 0.8, 0.2, 1);',
    '--ml-font-family: system-ui, "Segoe UI", sans-serif;',
    '--ml-font-bold: 700;',
  ])
})

test('writes a shadow with a transparent color', () => {
  const px = (value) => ({ value, unit: 'px' })
  const shadowColor = { ...color('#17202a').$value, alpha: 0.16 }
  const css = toCss({
    shadow: {
      $type: 'shadow',
      $value: { color: shadowColor, offsetX: px(0), offsetY: px(4), blur: px(16), spread: px(0) },
    },
  })

  assert.match(css, /--ml-shadow: 0px 4px 16px 0px rgb\(23 32 42 \/ 0\.16\);/)
})

test('rejects invalid tokens and names them', () => {
  const invalid = {
    'unknown type': { $type: 'colour', $value: '#ffffff' },
    'missing type': { $value: 4 },
    'bad unit': { $type: 'dimension', $value: { value: 4, unit: 'pt' } },
    'missing unit': { $type: 'dimension', $value: 4 },
    'bad weight': { $type: 'fontWeight', $value: 'heavy' },
    'bad curve': { $type: 'cubicBezier', $value: [0, 1] },
    'bad hex': { $type: 'color', $value: { colorSpace: 'srgb', components: [0, 0, 0], hex: 'black' } },
    'hex different from components': {
      $type: 'color',
      $value: { colorSpace: 'srgb', components: [0, 0, 0], hex: '#ffffff' },
    },
  }

  for (const [name, token] of Object.entries(invalid)) {
    assert.throws(() => toCss({ group: { broken: token } }), /group\.broken/, name)
  }
})

test('check mode fails when a generated file is out of date', (context) => {
  const copy = mkdtempSync(join(tmpdir(), 'menulabs-tokens-'))
  context.after(() => rmSync(copy, { recursive: true }))
  for (const file of ['build.mjs', 'menulabs.tokens.json', 'tokens.css', 'DesignTokens.kt']) {
    copyFileSync(join(directory, file), join(copy, file))
  }
  const check = () => spawnSync(process.execPath, [join(copy, 'build.mjs'), '--check'], { encoding: 'utf8' })

  assert.equal(check().status, 0)

  const changed = structuredClone(tokens)
  changed.radius.control.$value.value += 1
  writeFileSync(join(copy, 'menulabs.tokens.json'), JSON.stringify(changed))
  const result = check()

  assert.equal(result.status, 1)
  assert.match(result.stderr, /tokens\.css/)
  assert.match(result.stderr, /DesignTokens\.kt/)
})

function contrast(first, second) {
  const luminance = (path) => {
    const token = path.split('.').reduce((node, key) => node[key], tokens.color)
    const [red, green, blue] = [1, 3, 5].map((start) => {
      const channel = parseInt(token.$value.hex.slice(start, start + 2), 16) / 255
      return channel <= 0.04045 ? channel / 12.92 : ((channel + 0.055) / 1.055) ** 2.4
    })
    return 0.2126 * red + 0.7152 * green + 0.0722 * blue
  }
  const [dark, light] = [luminance(first), luminance(second)].sort((a, b) => a - b)
  return (light + 0.05) / (dark + 0.05)
}

const pages = ['surface.base', 'surface.raised']
const text = [
  ['text.primary', [...pages, 'attention.background', 'selected.background']],
  ['text.secondary', pages],
  ['action.background', [...pages, 'selected.background']],
  ['action.text', ['action.background', 'action.pressed']],
  ['success.text', [...pages, 'success.background']],
  ['warning.text', [...pages, 'warning.background']],
  ['error.text', [...pages, 'error.background']],
]
const components = [
  ['border.control', pages],
  ['focus', pages],
]

for (const [minimum, pairs] of [[4.5, text], [3, components]]) {
  for (const [foreground, backgrounds] of pairs) {
    for (const background of backgrounds) {
      test(`${foreground} on ${background} has a contrast of at least ${minimum}`, () => {
        const actual = contrast(foreground, background)
        assert.ok(actual >= minimum, `${foreground} on ${background}: ${actual.toFixed(2)}`)
      })
    }
  }
}
