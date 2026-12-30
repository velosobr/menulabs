import assert from 'node:assert/strict'
import { spawnSync } from 'node:child_process'
import { copyFileSync, mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { test } from 'node:test'
import { fileURLToPath } from 'node:url'
import { brotliDecompressSync } from 'node:zlib'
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

test('writes the dark colors only for pages that follow the system theme', () => {
  const css = toCss({ color: { focus: color('#07602f') }, dark: { color: { focus: color('#d5f2dd') } } })
  const [light, dark] = css.split('@media (prefers-color-scheme: dark)')

  assert.match(light, /:root \{\n  --ml-color-focus: #07602f;\n\}/)
  assert.match(dark, /:root\[data-theme='system'\] \{\n    --ml-color-focus: #d5f2dd;/)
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

function contrast(colors, first, second) {
  const luminance = (path) => {
    const token = path.split('.').reduce((node, key) => node[key], colors)
    const [red, green, blue] = [1, 3, 5].map((start) => {
      const channel = parseInt(token.$value.hex.slice(start, start + 2), 16) / 255
      return channel <= 0.04045 ? channel / 12.92 : ((channel + 0.055) / 1.055) ** 2.4
    })
    return 0.2126 * red + 0.7152 * green + 0.0722 * blue
  }
  const [dark, light] = [luminance(first), luminance(second)].sort((a, b) => a - b)
  return (light + 0.05) / (dark + 0.05)
}

const pages = ['surface.base', 'surface.raised', 'surface.sunken', 'surface.floating']
const text = [
  ['text.primary', pages],
  ['text.secondary', pages],
  ['action.background', pages],
  ['action.text', ['action.background', 'action.pressed']],
  ['selected.text', ['selected.background']],
  ['attention.text', ['attention.background']],
  ['success.text', [...pages, 'success.background']],
  ['warning.text', [...pages, 'warning.background']],
  ['error.text', [...pages, 'error.background']],
  ['info.text', [...pages, 'info.background']],
  ['error.notice', ['error.background']],
  ['danger.text', ['danger.background']],
  ['danger.background', pages],
  ['inverse.text', ['inverse.background']],
  ['inverse.action', ['inverse.background']],
]
const components = [
  ['border.control', pages],
  ['focus', pages],
]

for (const [theme, colors] of [['light', tokens.color], ['dark', tokens.dark.color]]) {
  for (const [minimum, pairs] of [[4.5, text], [3, components]]) {
    for (const [foreground, backgrounds] of pairs) {
      for (const background of backgrounds) {
        test(`${theme}: ${foreground} on ${background} has a contrast of at least ${minimum}`, () => {
          const actual = contrast(colors, foreground, background)
          assert.ok(actual >= minimum, `${foreground} on ${background}: ${actual.toFixed(2)}`)
        })
      }
    }
  }
}

test('both themes have the same colors', () => {
  const names = (colors) => toCss({ color: colors }).match(/--[\w-]+/g)
  assert.deepEqual(names(tokens.dark.color), names(tokens.color))
})

test('the first family of each style is in the repository, with its license, in at most 60 KB', () => {
  const families = [tokens.font.family.body, tokens.font.family.heading].map(({ $value }) => $value[0])
  const css = readFileSync(join(directory, 'fonts.css'), 'utf8')
  const sizes = families.map((family) => {
    const file = `fonts/${family.toLowerCase()}`
    assert.ok(css.includes(`font-family: ${family};`) && css.includes(`url('${file}.woff2')`), family)
    assert.match(readFileSync(join(directory, `${file}-OFL.txt`), 'utf8'), /SIL Open Font License/)
    return readFileSync(join(directory, `${file}.woff2`)).length
  })
  assert.ok(sizes.reduce((total, size) => total + size) <= 60 * 1024, sizes.join(' + '))
})

const knownTables = (
  'cmap head hhea hmtx maxp name OS/2 post cvt  fpgm glyf loca prep CFF  VORG EBDT EBLC gasp hdmx kern LTSH PCLT ' +
  'VDMX vhea vmtx BASE GDEF GPOS GSUB EBSC JSTF MATH CBDT CBLC COLR CPAL SVG  sbix acnt avar bdat bloc bsln cvar ' +
  'fdsc feat fmtx fvar gvar hsty just lcar mort morx opbd prop trak Zapf Silf Glat Gloc Feat Sill'
).match(/.{4}(?= |$)/g)

function browserFontTables(font) {
  let position = 48
  const number = () => {
    let value = 0
    let byte
    do {
      byte = font[position++]
      value = value * 128 + (byte & 127)
    } while (byte & 128)
    return value
  }
  const directory = Array.from({ length: font.readUInt16BE(12) }, () => {
    const flags = font[position++]
    const known = flags & 63
    const tag = known === 63 ? font.toString('latin1', position, (position += 4)) : knownTables[known]
    const isRebuilt = ['glyf', 'loca'].includes(tag) ? flags >> 6 !== 3 : flags >> 6 !== 0
    const length = number()
    return { tag, isRebuilt, length: isRebuilt ? number() : length }
  })
  const data = brotliDecompressSync(font.subarray(position, position + font.readUInt32BE(20)))
  let start = 0
  return directory.flatMap(({ tag, isRebuilt, length }) => {
    const content = data.subarray(start, (start += length))
    return isRebuilt || tag === 'head' ? [] : [[tag, content]]
  })
}

function appFontTables(font) {
  return new Map(
    Array.from({ length: font.readUInt16BE(4) }, (_, index) => {
      const entry = 12 + index * 16
      const start = font.readUInt32BE(entry + 8)
      return [font.toString('latin1', entry, entry + 4), font.subarray(start, start + font.readUInt32BE(entry + 12))]
    }),
  )
}

for (const family of ['figtree', 'gabarito']) {
  test(`the app has the same ${family} as the browser`, () => {
    const browser = browserFontTables(readFileSync(join(directory, `fonts/${family}.woff2`)))
    const app = appFontTables(readFileSync(join(directory, `../app/dashboard/src/commonMain/composeResources/font/${family}.ttf`)))

    for (const name of ['cmap', 'fvar', 'name']) assert.ok(browser.some(([tag]) => tag === name), name)
    for (const [tag, content] of browser) assert.ok(app.get(tag)?.equals(content), tag)
  })
}
