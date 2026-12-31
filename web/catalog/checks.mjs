import { readFileSync } from 'node:fs'
import { createRequire } from 'node:module'

const axe = readFileSync(createRequire(import.meta.url).resolve('axe-core/axe.min.js'), 'utf8')

export async function accessibility(page) {
  return page.evaluate(`${axe}; axe.run().then(({ violations, incomplete }) =>
    [...violations, ...incomplete.filter(({ id }) => id === 'color-contrast')]
      .flatMap(({ id, nodes }) => nodes.map(({ html, any }) => id + ': ' + (any[0]?.message ?? '') + ' ' + html.slice(0, 160))))`)
}

export function touchArea(page, minimum = 44) {
  return page.evaluate((min) => {
    const controls = document.querySelectorAll('a[href], button, input:not([type="hidden"]), select, textarea, summary')
    return [...controls].flatMap((control) => {
      if (!control.checkVisibility({ visibilityProperty: true }) || getComputedStyle(control).display === 'inline') return []
      const { width, height } = (control.closest('label') ?? control).getBoundingClientRect()
      return width + 0.5 < min || height + 0.5 < min
        ? [`${control.outerHTML.slice(0, 120)} has ${Math.round(width)} x ${Math.round(height)} px`]
        : []
    })
  }, minimum)
}

export function overflow(page) {
  return page.evaluate(() => {
    const problems = []
    const root = document.documentElement
    const describe = (element) => (element.textContent.trim() || element.outerHTML).slice(0, 60)
    const scrolls = (style) => /auto|scroll/.test(style.overflowX + style.overflowY)
    const paints = (style) =>
      style.overflowX !== 'visible' || style.borderTopWidth !== '0px' || style.boxShadow !== 'none' || !/, 0\)$|transparent/.test(style.backgroundColor)

    if (root.scrollWidth > root.clientWidth) problems.push(`the page has ${root.scrollWidth} px in a screen of ${root.clientWidth}`)

    const texts = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT)
    while (texts.nextNode()) {
      const parent = texts.currentNode.parentElement
      if (!texts.currentNode.data.trim() || !parent.checkVisibility({ visibilityProperty: true })) continue
      const range = document.createRange()
      range.selectNodeContents(texts.currentNode)
      const text = range.getBoundingClientRect()
      for (let box = parent; box && box !== document.body; box = box.parentElement) {
        const style = getComputedStyle(box)
        if (scrolls(style) || style.clipPath !== 'none') break
        if (style.display === 'inline' || style.display === 'contents') continue
        const { left, right, top, bottom } = box.getBoundingClientRect()
        if (text.left < left - 1 || text.right > right + 1 || (paints(style) && (text.top < top - 4 || text.bottom > bottom + 4))) {
          problems.push(`"${describe(parent)}" is cut or leaves its box`)
          break
        }
      }
    }
    return problems
  })
}

// When Tab leaves the page, Chrome can move the focus to the first control again some steps later.
export async function keyboard(page) {
  await page.evaluate(() => {
    const scope = document.querySelector('dialog:modal') ?? document
    const isRadio = (element) => element.matches('input[type="radio"]')
    const all = [...scope.querySelectorAll('a[href], button, input, select, textarea, summary, [tabindex="0"]')].filter(
      (element) => !element.disabled && element.checkVisibility({ visibilityProperty: true }),
    )
    const expected = all.filter((element) => {
      if (!isRadio(element)) return true
      const group = all.filter((other) => isRadio(other) && other.name === element.name)
      return element === (group.find((other) => other.checked) ?? group[0])
    })
    const seen = new Set()
    let last

    const canvas = document.createElement('canvas').getContext('2d', { willReadFrequently: true })
    const colors = new Map()
    const colorOf = (value) => {
      if (!colors.has(value)) {
        canvas.clearRect(0, 0, 1, 1)
        canvas.fillStyle = value
        canvas.fillRect(0, 0, 1, 1)
        colors.set(value, [...canvas.getImageData(0, 0, 1, 1).data])
      }
      return colors.get(value)
    }
    const luminance = (color) => {
      const [red, green, blue] = color.map((part) => (part / 255 <= 0.04045 ? part / 255 / 12.92 : ((part / 255 + 0.055) / 1.055) ** 2.4))
      return 0.2126 * red + 0.7152 * green + 0.0722 * blue
    }
    const contrast = (first, second) => {
      const [dark, light] = [luminance(first), luminance(second)].sort((a, b) => a - b)
      return (light + 0.05) / (dark + 0.05)
    }
    const backgroundBehind = (element) => {
      for (let box = element.parentElement; box; box = box.parentElement) {
        const color = colorOf(getComputedStyle(box).backgroundColor)
        if (color[3] === 255) return color
      }
      return [255, 255, 255, 255]
    }

    function problemOf(element) {
      const candidates = [element, element.parentElement, element.parentElement?.parentElement].filter(Boolean)
      const ring = candidates.find((candidate) => {
        const style = getComputedStyle(candidate)
        return style.outlineStyle !== 'none' && parseFloat(style.outlineWidth) >= 2
      })
      if (!ring) return 'has no visible focus'

      const style = getComputedStyle(ring)
      const ratio = contrast(colorOf(style.outlineColor), backgroundBehind(ring))
      if (ratio < 3) return `has a focus with a contrast of ${ratio.toFixed(2)}`

      const reach = parseFloat(style.outlineWidth) + parseFloat(style.outlineOffset) - 0.5
      const box = ring.getBoundingClientRect()
      const outline = { left: box.left - reach, right: box.right + reach, top: box.top - reach, bottom: box.bottom + reach }
      for (let clip = ring.parentElement; clip; clip = clip.parentElement) {
        const overflow = getComputedStyle(clip)
        if (clip === document.body || clip === document.documentElement || overflow.overflowX === 'visible') continue
        const limit = clip.getBoundingClientRect()
        if (outline.left < limit.left || outline.right > limit.right || outline.top < limit.top || outline.bottom > limit.bottom)
          return 'has a focus that is cut'
      }
      if (outline.left < 0 || outline.right > innerWidth) return 'has a focus that is cut'

      const target = element.getBoundingClientRect()
      const x = Math.min(Math.max(target.left + target.width / 2, 1), innerWidth - 1)
      const y = Math.min(Math.max(target.top + target.height / 2, 1), innerHeight - 1)
      const top = document.elementFromPoint(x, y)
      const label = element.closest('label')
      if (!top || !(element.contains(top) || top.contains(element) || label?.contains(top))) return 'is covered when it has the focus'
    }

    const name = (element) => element.outerHTML.replace(/ class="[^"]*"/, '').slice(0, 120)
    window.focusStep = () => {
      const element = document.activeElement
      if (!element || element === document.body || element === end) return { ended: true }
      const repeated = seen.has(element)
      const stayed = element === last
      last = element
      seen.add(element)
      return { repeated, stayed, name: name(element), problem: repeated ? undefined : problemOf(element) }
    }
    window.focusMissing = () => expected.filter((element) => !seen.has(element)).map(name)
    window.focusCount = expected.length

    const mark = (tabIndex) => {
      const element = document.createElement('span')
      element.tabIndex = tabIndex
      element.style.position = 'fixed'
      return element
    }
    const start = mark(-1)
    const end = mark(0)
    const container = scope === document ? document.body : scope
    container.prepend(start)
    container.append(end)
    window.focusClear = () => [start, end].forEach((element) => element.remove())
    start.focus({ preventScroll: true })
  })

  const problems = []
  let previous = 'the start'
  let stays = 0
  const limit = (await page.evaluate('window.focusCount')) * 3 + 20
  for (let step = 0; step < limit; step++) {
    await page.keyboard.press('Tab')
    const { ended, repeated, stayed, name, problem } = await page.evaluate('window.focusStep()')
    if (ended) break
    // Date and time fields have a stop for each part.
    stays = stayed ? stays + 1 : 0
    if (stays > 6 || (repeated && !stayed)) break
    if (problem) problems.push(`${name} ${problem}`)
    previous = name
  }
  const missing = await page.evaluate('window.focusMissing()')
  await page.evaluate('window.focusClear()')
  if (missing.length > 0) problems.push(`Tab stops at ${previous} and does not reach ${missing[0]}`)
  return problems
}

export const allChecks = { accessibility, touchArea, overflow, keyboard }
