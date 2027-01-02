import { execFileSync } from 'node:child_process'
import { mkdirSync, writeFileSync } from 'node:fs'
import { setTimeout as wait } from 'node:timers/promises'
import { parseArgs } from 'node:util'
import { openTab } from './chrome-tab.mjs'
import { MAX_USABLE_MS, observeVisit, readVisit, slow4g } from './first-visit.mjs'

const pages = { Store: 'brasa-27', Product: 'brasa-27/products/x-salada', Order: 'brasa-27/checkout' }
const CART = 'menulabs-cart:brasa-27'
const SILENCE_MS = 500

const { values: options } = parseArgs({
  options: {
    device: { type: 'string' },
    rehearsal: { type: 'boolean', default: false },
    visits: { type: 'string', default: '5' },
    'cpu-slowdown': { type: 'string', default: '1' },
  },
})
const site = process.env.MENULABS_BFF_URL ?? 'http://localhost:8081'
const { port } = new URL(site)
const cpuSlowdown = Number(options['cpu-slowdown'])

const run = (...args) => execFileSync('adb', args, { encoding: 'utf8', stdio: ['ignore', 'pipe', 'ignore'] }).trim()
const connected = run('devices').split('\n').slice(1).map((line) => line.split('\t')).filter(([, state]) => state === 'device').map(([id]) => id)
const isEmulator = (id) => run('-s', id, 'shell', 'getprop', 'ro.kernel.qemu') === '1' || run('-s', id, 'shell', 'getprop', 'ro.boot.qemu') === '1'
const candidates = connected.filter((id) => (options.device ? id === options.device : true)).filter((id) => options.rehearsal || !isEmulator(id))
if (candidates.length !== 1) {
  console.error(`Connect one phone, or choose it with --device. An emulator is not a phone: it only serves for a --rehearsal. Found: ${connected.join(', ') || 'none'}`)
  process.exit(1)
}

const adb = (...args) => run('-s', candidates[0], ...args)
const property = (name) => adb('shell', 'getprop', name)
if (!adb('shell', 'dumpsys', 'power').includes('mWakefulness=Awake')) {
  console.error('Turn the screen of the phone on and unlock it.')
  process.exit(1)
}

/** Runs in the page, before anything else. */
function fillCart(key) {
  const line = { id: 'phone', item: { productId: 'x-salada', options: [], quantity: 1 }, unitPrice: 2200, names: {}, hasNote: false }
  localStorage.setItem(key, JSON.stringify({ version: 1, savedAt: Date.now(), lines: [line] }))
}

async function visit(tab, address, network) {
  const pending = new Set()
  let lastActivity = Date.now()
  const note = (change) => (event) => {
    change(event.requestId)
    lastActivity = Date.now()
  }
  tab.on('Network.requestWillBeSent', note((id) => pending.add(id)))
  tab.on('Network.loadingFinished', note((id) => pending.delete(id)))
  tab.on('Network.loadingFailed', note((id) => pending.delete(id)))

  await tab.send('Page.bringToFront')
  await tab.send('Network.enable')
  await tab.send('Network.setCacheDisabled', { cacheDisabled: true })
  if (network) await tab.send('Network.emulateNetworkConditions', network)
  await tab.send('Emulation.setCPUThrottlingRate', { rate: cpuSlowdown })
  await tab.send('Page.enable')
  await tab.send('Page.addScriptToEvaluateOnNewDocument', { source: `(${observeVisit})();(${fillCart})('${CART}')` })
  const { errorText } = await tab.send('Page.navigate', { url: `${site}/${address}` })
  if (errorText) throw new Error(`${address} did not open: ${errorText}`)

  const deadline = Date.now() + 30_000
  const isDone = () => tab.evaluate("window.measured?.largestPaint > 0 && performance.getEntriesByName('storefront-ready').length > 0")
  while (pending.size > 0 || Date.now() - lastActivity < SILENCE_MS || !(await isDone())) {
    if (Date.now() > deadline) throw new Error(`${address} was not ready in 30 seconds. Is Chrome visible on the phone?`)
    await wait(100)
  }
  await tab.evaluate(`localStorage.removeItem('${CART}')`)
  return tab.evaluate(`(${readVisit})()`)
}

const reversed = adb('reverse', '--list').includes(`tcp:${port} `)
if (!reversed) adb('reverse', `tcp:${port}`, `tcp:${port}`)
const devtools = adb('forward', 'tcp:0', 'localabstract:chrome_devtools_remote')
const results = {}
try {
  adb('shell', 'monkey', '-p', 'com.android.chrome', '-c', 'android.intent.category.LAUNCHER', '1')
  for (const [name, address] of Object.entries(pages)) {
    for (const [condition, network] of Object.entries({ limited: slow4g, cable: undefined })) {
      const visits = []
      for (let count = 0; count < Number(options.visits); count++) {
        const tab = await openTab(`http://127.0.0.1:${devtools}`)
        try {
          visits.push(await visit(tab, address, network))
        } finally {
          await tab.close()
        }
      }
      ;(results[name] ??= {})[condition] = visits.toSorted((a, b) => a.usable - b.usable)
    }
  }
} finally {
  adb('forward', '--remove', `tcp:${devtools}`)
  if (!reversed) adb('reverse', '--remove', `tcp:${port}`)
}

const median = (visits) => visits[Math.floor(visits.length / 2)]
const milliseconds = (value) => `${Math.round(value)} ms`
const chrome = /versionName=([\d.]+)/.exec(adb('shell', 'dumpsys', 'package', 'com.android.chrome'))[1]
const notes = [
  `${property('ro.product.manufacturer')} ${property('ro.product.model')}, Android ${property('ro.build.version.release')}, Chrome ${chrome}`,
  `median of ${options.visits} first visits`,
  ...(cpuSlowdown === 1 ? [] : [`processor made ${cpuSlowdown} times slower`]),
]
const report = [
  ...(options.rehearsal ? ['**Rehearsal: this is not a phone, and the numbers prove nothing.**', ''] : []),
  `${notes.join(', ')}.`,
  '',
  '| Page | Usable on simulated 4G | Slowest visit | Goal (NF-01) | First content | Usable by cable, without limit | Downloaded |',
  '|---|---|---|---|---|---|---|',
  ...Object.entries(results).map(([name, { limited, cable }]) => {
    const { usable, firstPaint, kilobytes } = median(limited)
    return `| ${name} | **${milliseconds(usable)}** | ${milliseconds(limited.at(-1).usable)} | ${MAX_USABLE_MS} ms | ${milliseconds(firstPaint)} | ${milliseconds(median(cable).usable)} | ${kilobytes.toFixed(1)} KB |`
  }),
  '',
].join('\n')
mkdirSync(new URL('dist-pages/', import.meta.url), { recursive: true })
writeFileSync(new URL('dist-pages/phone.md', import.meta.url), report)
console.log(report)

const slow = Object.entries(results).filter(([, { limited }]) => median(limited).usable > MAX_USABLE_MS)
if (slow.length > 0) {
  console.error(`Above the goal: ${slow.map(([name]) => name).join(', ')}`)
  process.exit(1)
}
