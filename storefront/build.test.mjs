import assert from 'node:assert/strict'
import { readdirSync, readFileSync } from 'node:fs'
import { test } from 'node:test'
import { gzipSync } from 'node:zlib'

const MAX_KB = { js: 30, css: 15 }

const dist = new URL('dist/', import.meta.url)
const manifest = JSON.parse(readFileSync(new URL('manifest.json', dist), 'utf8'))
const files = readdirSync(new URL('assets/', dist)).map((name) => ({ name, content: readFileSync(new URL(`assets/${name}`, dist)) }))

for (const [extension, limit] of Object.entries(MAX_KB)) {
  test(`without the animation, the .${extension} files have at most ${limit} KB compressed`, (context) => {
    const size = files
      .filter(({ name }) => name.endsWith(`.${extension}`) && !name.startsWith('assembly-'))
      .reduce((total, { content }) => total + gzipSync(content).length, 0)
    context.diagnostic(`${(size / 1024).toFixed(1)} KB`)
    assert.ok(size > 0 && size <= limit * 1024, `${(size / 1024).toFixed(1)} KB`)
  })
}

test('the manifest lists every file, and each name changes with its content', () => {
  assert.deepEqual(Object.values(manifest).toSorted(), files.map(({ name }) => `/assets/${name}`).toSorted())
  for (const [name, url] of Object.entries(manifest)) {
    const [base, extension] = name.split('.')
    assert.match(url, new RegExp(`^/assets/${base}-[0-9A-Za-z]{8}\\.${extension}$`))
  }
})

test('the icons keep their shapes', () => {
  const sprite = files.find(({ name }) => name.startsWith('icons-')).content.toString()
  const names = readdirSync(new URL('icons/', import.meta.url)).filter((name) => name.endsWith('.svg'))
  assert.equal(sprite.match(/<symbol id="[\w-]+" viewBox="0 0 24 24"><(path|circle|rect|line)/g).length, names.length)
})

test('no file points to another address', () => {
  for (const { name, content } of files.filter(({ name: file }) => /\.(js|css|svg)$/.test(file))) {
    assert.deepEqual(content.toString().replaceAll('http://www.w3.org/2000/svg', '').match(/(https?:)?\/\/[\w.-]+/g), null, name)
  }
})
