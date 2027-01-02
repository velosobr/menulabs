const INTERVAL_MS = 60_000
const OLD_MS = 30_000
const TIMEOUT_MS = 10_000

type OnAdded = (element: Element) => void

const keyOf = (element: Element) => element.id || element.getAttribute('href') || element.tagName

const tagOf = (element: Element) => (element.cloneNode(false) as Element).outerHTML

function hasDistinctParts(element: Element): boolean {
  const keys = Array.from(element.children, keyOf)
  const isOnlyElements = Array.from(element.childNodes).every((node) => node.nodeType === Node.ELEMENT_NODE)
  return !['ARTICLE', 'TEMPLATE'].includes(element.tagName) && isOnlyElements && new Set(keys).size === keys.length
}

function replace(live: Element, next: Element, onAdded: OnAdded): Element {
  const hadFocus = live.contains(document.activeElement)
  const added = document.importNode(next, true)
  live.replaceWith(added)
  if (hadFocus) {
    if (!added.matches('a, button, input')) added.setAttribute('tabindex', '-1')
    ;(added as HTMLElement).focus({ preventScroll: true })
  }
  onAdded(added)
  return added
}

/** Changes in `live` only what is different between `known` and `next`, the last two versions of it. */
export function update(live: Element, known: Element, next: Element, onAdded: OnAdded): Element {
  if (known.outerHTML === next.outerHTML) return live
  if (tagOf(known) !== tagOf(next) || !hasDistinctParts(known) || !hasDistinctParts(next)) return replace(live, next, onAdded)

  const liveParts = new Map(Array.from(live.children, (part) => [keyOf(part), part]))
  const knownParts = new Map(Array.from(known.children, (part) => [keyOf(part), part]))
  const parts = Array.from(next.children, (part) => {
    const livePart = liveParts.get(keyOf(part))
    const knownPart = knownParts.get(keyOf(part))
    if (livePart && knownPart) return update(livePart, knownPart, part, onAdded)
    const added = document.importNode(part, true)
    onAdded(added)
    return added
  })
  const isInPlace = parts.length === live.children.length && parts.every((part, index) => part === live.children[index])
  if (!isInPlace) live.replaceChildren(...parts)
  return live
}

/**
 * Must run before any other script changes the page.
 * `keep` runs before each change, and what it returns runs after it.
 * What it returns reads the page again at once.
 */
export function followChanges(onAdded: OnAdded, keep?: () => () => void): () => Promise<void> {
  let known: Element = document.implementation.createHTMLDocument().importNode(document.body, true)
  let lastRead = Date.now()
  let reading: Promise<void> | undefined

  const readPage = async () => {
    try {
      const response = await fetch(location.pathname, { cache: 'no-cache', signal: AbortSignal.timeout(TIMEOUT_MS) })
      if (!response.ok) return
      const next = new DOMParser().parseFromString(await response.text(), 'text/html').body
      const restore = keep?.()
      update(document.body, known, next, onAdded)
      restore?.()
      known = next
      lastRead = Date.now()
    } catch {
      return
    }
  }
  const read = () => (reading ??= readPage().finally(() => (reading = undefined)))
  const readIfVisible = () => {
    if (!document.hidden) void read()
  }
  const readIfOld = () => {
    if (Date.now() - lastRead >= OLD_MS) readIfVisible()
  }

  setInterval(readIfVisible, INTERVAL_MS)
  document.addEventListener('visibilitychange', readIfOld)
  window.addEventListener('pageshow', readIfOld)
  return read
}
