import { build } from 'esbuild'
import { createHash } from 'node:crypto'
import { mkdirSync, readdirSync, readFileSync, rmSync, writeFileSync } from 'node:fs'
import { basename } from 'node:path'
import { fileURLToPath } from 'node:url'

const path = (name) => fileURLToPath(new URL(name, import.meta.url))
const assets = path('dist/assets')

function spriteOf(folder) {
  const symbols = readdirSync(folder)
    .filter((name) => name.endsWith('.svg'))
    .toSorted()
    .map((name) => {
      const icon = readFileSync(`${folder}/${name}`, 'utf8')
      const shapes = icon.slice(icon.indexOf('>', icon.indexOf('<svg')) + 1, icon.lastIndexOf('</svg>'))
      return `<symbol id="${basename(name, '.svg')}" viewBox="0 0 24 24">${shapes.replace(/\s*\n\s*/g, '')}</symbol>`
    })
  return `<svg xmlns="http://www.w3.org/2000/svg">${symbols.join('')}</svg>\n`
}

rmSync(path('dist'), { recursive: true, force: true })
mkdirSync(assets, { recursive: true })

const { metafile } = await build({
  absWorkingDir: path('.'),
  entryPoints: ['src/storefront.css', 'src/storefront.ts', 'src/assembly.ts'],
  outdir: assets,
  bundle: true,
  minify: true,
  format: 'esm',
  target: ['chrome109', 'safari16.4', 'firefox115'],
  loader: { '.woff2': 'file' },
  entryNames: '[name]-[hash]',
  assetNames: '[name]-[hash]',
  publicPath: '/assets',
  metafile: true,
  logLevel: 'warning',
})

const sprite = spriteOf(path('icons'))
const spriteName = `icons-${createHash('sha256').update(sprite).digest('hex').slice(0, 8)}.svg`
writeFileSync(`${assets}/${spriteName}`, sprite)

const names = [...Object.keys(metafile.outputs).map((output) => basename(output)), spriteName]
const manifest = Object.fromEntries(names.map((name) => [name.replace(/-[^-.]+(?=\.\w+$)/, ''), `/assets/${name}`]))
writeFileSync(path('dist/manifest.json'), `${JSON.stringify(manifest, null, 2)}\n`)
