// @vitest-environment node
import { spawnSync } from 'node:child_process'
import { cpSync, mkdirSync, mkdtempSync, rmSync, writeFileSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { dirname, join } from 'node:path'
import { expect, test } from 'vitest'

function lint(file: string, source: string) {
  const project = mkdtempSync(join(tmpdir(), 'menulabs-web-'))
  try {
    cpSync('.oxlintrc.json', join(project, '.oxlintrc.json'))
    mkdirSync(dirname(join(project, file)), { recursive: true })
    writeFileSync(join(project, file), source)
    return spawnSync(join(import.meta.dirname, 'node_modules/.bin/oxlint'), [], { cwd: project, encoding: 'utf8' })
  } finally {
    rmSync(project, { recursive: true })
  }
}

const importing = (path: string) => `import { x } from '${path}'\nexport const y = x\n`

test.each([
  ['src/core/api/a.ts', '@/features/stores/api/b'],
  ['src/core/api/a.ts', '../../features/stores/api/b'],
  ['src/core/a.ts', '../app/router'],
  ['src/features/stores/api/a.ts', '@/app/router'],
  ['src/features/stores/api/a.ts', '@/features/orders/api/b'],
  ['src/features/stores/api/a.ts', '../../orders/api/b'],
  ['src/features/stores/types.ts', '../orders/types'],
  ['src/features/stores/components/A.tsx', '@/mocks/handlers'],
  ['src/app/routes/a.tsx', '@/mocks/handlers'],
  ['src/app/routes/a.tsx', 'msw/http'],
  ['src/app/routes/a.tsx', '../../../catalog/sections'],
])('%s must not import %s', (file, path) => {
  expect(lint(file, importing(path)).stdout).toContain('no-restricted-imports')
})

test.each([
  ['src/app/routes/a.tsx', '@/features/stores/components/StoresScreen'],
  ['src/features/stores/components/A.tsx', '../api/b'],
  ['src/features/stores/api/a.ts', '@/core/api/generated/zod.gen'],
  ['src/core/ui/A.tsx', '../api/b'],
])('%s may import %s', (file, path) => {
  expect(lint(file, importing(path)).status).toBe(0)
})

test.each(["fetch('/api/x')", "localStorage.setItem('a', 'b')", "console.log('a')"])('%s is not allowed in a feature', (code) => {
  expect(lint('src/features/stores/api/a.ts', `${code}\n`).stdout).toMatch(/no-restricted-globals|no-console/)
})
