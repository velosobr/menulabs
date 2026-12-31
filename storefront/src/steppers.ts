export const readUnits = (input: HTMLInputElement) => Number(input.value)

const holderOf = (element: Element) => element.closest('.option, .add-bar')

/** Adds `step` to the units beside a button, and keeps the focus on a button that is still there. */
export function addUnits(button: HTMLElement, step: number): void {
  const holder = holderOf(button)
  const input = holder?.querySelector<HTMLInputElement>('input[type=number]')
  if (!input) return
  input.value = String(readUnits(input) + step)
  showUnits(input, true)
  if (button.offsetParent) return
  const next = readUnits(input) > 0 ? '.stepper [data-step="1"]' : '.add'
  holder?.querySelector<HTMLElement>(next)?.focus()
}

export function showUnits(input: HTMLInputElement, canIncrease: boolean): void {
  const holder = holderOf(input)
  const units = readUnits(input)
  const isOption = input.dataset.option !== undefined
  const total = holder?.querySelector('.stepper b')
  if (total && total.textContent !== input.value) total.textContent = input.value
  if (isOption) {
    holder?.classList.toggle('chosen', units > 0)
    holder?.querySelector('.stepper')?.toggleAttribute('hidden', units === 0)
    holder?.querySelector('.add')?.toggleAttribute('hidden', units > 0)
  }
  for (const button of holder?.querySelectorAll<HTMLElement>('[data-step]') ?? []) {
    const isPossible = button.dataset.step === '1' ? canIncrease : units > (isOption ? 0 : 1)
    button.setAttribute('aria-disabled', String(!isPossible))
  }
}
