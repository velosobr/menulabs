// The values that Lighthouse applies to simulate a mid-range phone on slow 4G.
export const slow4g = { offline: false, latency: 562.5, downloadThroughput: (1474.56 * 1024) / 8, uploadThroughput: (675 * 1024) / 8 }

export async function measureVisit(page, address, { base, network, cpuSlowdown = 1 }) {
  const session = await page.context().newCDPSession(page)
  await session.send('Network.enable')
  await session.send('Network.setCacheDisabled', { cacheDisabled: true })
  if (network) await session.send('Network.emulateNetworkConditions', network)
  await session.send('Emulation.setCPUThrottlingRate', { rate: cpuSlowdown })
  await page.addInitScript(() => {
    window.measured = { largestPaint: 0, shift: 0 }
    new PerformanceObserver((list) => (window.measured.largestPaint = list.getEntries().at(-1).startTime)).observe({ type: 'largest-contentful-paint', buffered: true })
    new PerformanceObserver((list) => list.getEntries().forEach(({ value }) => (window.measured.shift += value))).observe({ type: 'layout-shift', buffered: true })
  })
  await page.goto(`${base}/${address}`, { waitUntil: 'networkidle' })
  await page.waitForFunction(() => window.measured.largestPaint > 0)
  const result = await page.evaluate(() => {
    const files = [...performance.getEntriesByType('navigation'), ...performance.getEntriesByType('resource')]
    return {
      ...window.measured,
      firstPaint: performance.getEntriesByName('first-contentful-paint')[0].startTime,
      ready: performance.getEntriesByName('storefront-ready')[0].startTime,
      kilobytes: files.reduce((total, { transferSize }) => total + transferSize, 0) / 1024,
      requests: files.length,
    }
  })
  return { ...result, usable: Math.max(result.largestPaint, result.ready) }
}
