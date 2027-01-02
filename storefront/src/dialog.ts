import { fromTemplate } from './text'

/** Opens a dialog of the page, and says whether the customer pressed its main button. */
export function ask(template: string, values: Record<string, string> = {}): Promise<boolean> {
  const dialog = fromTemplate(template, values) as HTMLDialogElement
  document.body.append(dialog)
  dialog.showModal()
  return new Promise((resolve) => {
    dialog.addEventListener('click', ({ target }) => {
      const pressed = (target as Element).closest('button')
      if (pressed) dialog.close(pressed.value)
    })
    dialog.addEventListener('close', () => {
      dialog.remove()
      resolve(dialog.returnValue === 'go')
    })
  })
}
