export const MAX_USABLE_MS = 3000

// The values that Lighthouse applies to simulate slow 4G.
export const slow4g = { offline: false, latency: 562.5, downloadThroughput: (1474.56 * 1024) / 8, uploadThroughput: (675 * 1024) / 8 }

/** Runs in the page, before anything else. */
export function observeVisit() {
  window.measured = { largestPaint: 0, shift: 0 }
  new PerformanceObserver((list) => (window.measured.largestPaint = list.getEntries().at(-1).startTime)).observe({ type: 'largest-contentful-paint', buffered: true })
  new PerformanceObserver((list) => list.getEntries().forEach(({ value }) => (window.measured.shift += value))).observe({ type: 'layout-shift', buffered: true })
}

/** Runs in the page, after everything arrived. */
export function readVisit() {
  const files = [...performance.getEntriesByType('navigation'), ...performance.getEntriesByType('resource')]
  const ready = performance.getEntriesByName('storefront-ready')[0].startTime
  return {
    ...window.measured,
    firstPaint: performance.getEntriesByName('first-contentful-paint')[0].startTime,
    ready,
    usable: Math.max(window.measured.largestPaint, ready),
    kilobytes: files.reduce((total, { transferSize }) => total + transferSize, 0) / 1024,
    requests: files.length,
  }
}
