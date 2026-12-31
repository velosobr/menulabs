import type { CartLine } from './cart'
import { fromTemplate } from './text'

const VISIBLE_MS = 10_000

/** What it returns shows, for a while, that a line was removed. */
export function offerUndo(restore: (line: CartLine, index: number) => void): (line: CartLine, index: number, name: string) => void {
  const host = document.getElementById('undo')
  let timer = 0

  const hide = () => {
    clearTimeout(timer)
    host?.replaceChildren()
  }
  const hideWhenIdle = () => {
    clearTimeout(timer)
    timer = window.setTimeout(() => (host?.querySelector(':focus-visible, :hover') ? hideWhenIdle() : hide()), VISIBLE_MS)
  }

  return (line, index, name) => {
    host?.replaceChildren(fromTemplate('undo-template', { name }))
    const button = document.getElementById('undo-button')
    button?.addEventListener('click', () => {
      hide()
      restore(line, index)
    })
    button?.focus()
    hideWhenIdle()
  }
}
