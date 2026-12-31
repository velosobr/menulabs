import { groupsOf, priceProduct, priceSoFar, unitsOf, type OptionGroup, type Product, type SelectedOption } from '../../rules-ts/product-price.ts'
import type { NewLine } from './cart'
import { moneyFormat } from './money'
import { addUnits, readUnits, showUnits } from './steppers'
import { write } from './text'

export interface Assembly {
  /** Keeps the choices while the page changes. What it returns puts them back, and tells the customer which ones sold out. */
  keep: () => () => void
}

/** `chosen` is the item of the cart that the customer edits. */
export function assembleProduct(form: HTMLFormElement, chosen?: NewLine): Assembly {
  let product = readProduct(form)
  const format = moneyFormat(form.dataset.currency)
  const quantity = form.elements.namedItem('quantity') as HTMLInputElement
  const note = form.elements.namedItem('note') as HTMLTextAreaElement
  let triedToAdd = false
  let lastSize: string | undefined

  const readSelection = () => ({
    variantId: form.querySelector<HTMLInputElement>('[name=variant]:checked')?.value,
    options: groupElements(form).flatMap(optionsOf),
  })

  const update = () => {
    const selection = readSelection()
    lastSize = selection.variantId ?? lastSize
    const groups = groupsOf(product, lastSize)
    showMissingSize(form, selection.variantId === undefined)
    for (const element of groupElements(form)) {
      const group = groups.find(({ id }) => id === element.dataset.group)
      if (group) showGroup(element, group, lastSize, triedToAdd)
    }

    const unitPrice = priceSoFar(product, selection) ?? 0
    const isKnown = unitPrice > 0 || 'unitPrice' in priceProduct(product, selection)
    const price = isKnown ? format(unitPrice * readUnits(quantity)) : ''
    for (const element of form.querySelectorAll('.price')) write(element, price)
    showUnits(quantity, readUnits(quantity) < Number(quantity.max))
    const length = form.querySelector('#note-length span')
    if (length) write(length, String(note.value.length))
    const button = form.querySelector<HTMLButtonElement>('.add-bar .button')
    if (button) button.disabled = button.classList.contains('unavailable')
    button?.querySelector('.to-add')?.toggleAttribute('hidden', chosen !== undefined)
    button?.querySelector('.to-save')?.toggleAttribute('hidden', chosen === undefined)
  }

  const choose = (choices: Map<string, { units: number; name: string }>) => {
    for (const input of form.querySelectorAll('input')) {
      if (input === quantity) continue
      putUnits(input, choices.get(keyOf(input))?.units ?? 0)
      choices.delete(keyOf(input))
    }
    showLostChoices(form, Array.from(choices.values(), ({ name }) => name))
    update()
  }

  const keep = () => {
    const inputs = Array.from(form.querySelectorAll('input')).filter((input) => input !== quantity && readUnitsOf(input) > 0)
    const kept = new Map(inputs.map((input) => [keyOf(input), { units: readUnitsOf(input), name: nameOf(input) }]))
    const focused = document.activeElement as HTMLElement
    const focusedKey = form.contains(focused) ? keyOf(focused) : undefined

    return () => {
      product = readProduct(form)
      choose(kept)
      if (focused.isConnected || !focusedKey) return
      const control = Array.from(form.querySelectorAll<HTMLElement>('input, button')).find((element) => keyOf(element) === focusedKey)
      control?.removeAttribute('tabindex')
      control?.focus({ preventScroll: true })
    }
  }

  const add = () => {
    const { variantId, options } = readSelection()
    const result = priceProduct(product, { variantId, options })
    triedToAdd = !('unitPrice' in result)
    hideLostChoices(form)
    update()
    if (!('unitPrice' in result)) return goToFirstError(form)

    const typed = note.value.trim()
    const item = { productId: product.id, ...(variantId && { variantId }), options, quantity: readUnits(quantity), ...(typed && { note: typed }) }
    const detail: NewLine = { item, unitPrice: result.unitPrice, names: namesOf(form) }
    form.dispatchEvent(new CustomEvent('item-ready', { detail, bubbles: true, cancelable: true }))
  }

  form.addEventListener('change', update)
  note.addEventListener('input', update)
  form.addEventListener('click', ({ target }) => {
    const step = (target as Element).closest<HTMLElement>('[data-step]')
    if (!step || step.getAttribute('aria-disabled') === 'true') return
    addUnits(step, Number(step.dataset.step))
    update()
  })
  form.querySelector('#lost-choices button')?.addEventListener('click', () => {
    hideLostChoices(form)
    form.querySelector<HTMLElement>('.add-bar .button')?.focus()
  })
  form.addEventListener('submit', (event) => {
    event.preventDefault()
    add()
  })
  // The browser can bring back the choices of an earlier visit after this script runs.
  window.addEventListener('pageshow', update)
  if (chosen) {
    quantity.value = String(chosen.item.quantity)
    note.value = chosen.item.note ?? ''
    choose(choicesOf(chosen))
  } else update()
  return { keep }
}

const readProduct = (form: HTMLElement) => JSON.parse(form.querySelector<HTMLElement>('#product-data')?.dataset.product ?? '') as Product

const keyOf = (control: HTMLElement) =>
  [control.getAttribute('name'), control.dataset.option ?? control.getAttribute('value'), control.getAttribute('aria-label'), control.getAttribute('type')]
    .slice(0, control instanceof HTMLInputElement ? 2 : 4)
    .join(' ')

const nameOf = (input: HTMLElement) => input.closest('.option')?.querySelector('span')?.textContent ?? ''

function choicesOf({ item, names }: NewLine): Map<string, { units: number; name: string }> {
  const options = item.options.map(({ groupId, optionId, quantity }) => {
    const key = `${groupId} ${optionId}`
    return [`group-${key}`, { units: quantity, name: names[key] ?? '' }] as const
  })
  const size = item.variantId ? [[`variant ${item.variantId}`, { units: 1, name: names.variant ?? '' }] as const] : []
  return new Map([...size, ...options])
}

function namesOf(form: HTMLElement): Record<string, string> {
  const size = form.querySelector<HTMLInputElement>('[name=variant]:checked')
  const options = groupElements(form).flatMap((group) =>
    inputsOf(group)
      .filter((input) => readUnitsOf(input) > 0)
      .map((input) => [`${group.dataset.group} ${input.dataset.option ?? input.value}`, nameOf(input)]),
  )
  return { product: form.querySelector('h1')?.textContent ?? '', ...(size && { variant: nameOf(size) }), ...Object.fromEntries(options) }
}

const readUnitsOf = (input: HTMLInputElement) => (input.type === 'number' ? readUnits(input) : Number(input.checked))

function putUnits(input: HTMLInputElement, units: number): void {
  if (input.type === 'number') input.value = String(units)
  else input.checked = units > 0
}

function showLostChoices(form: HTMLElement, names: string[]): void {
  const notice = form.querySelector<HTMLElement>('#lost-choices .notice')
  const list = notice?.querySelector('.names')
  if (!notice || !list || names.length === 0) return
  const known = notice.hidden ? [] : [list.textContent]
  write(list, [...known, ...names].join(', '))
  notice.hidden = false
}

const hideLostChoices = (form: HTMLElement) => form.querySelector('#lost-choices .notice')?.toggleAttribute('hidden', true)

function showMissingSize(form: HTMLElement, isMissing: boolean): void {
  const sizes = form.querySelector('#sizes')
  sizes?.classList.toggle('invalid', isMissing)
  sizes?.querySelector('[data-error]')?.toggleAttribute('hidden', !isMissing)
}

const groupElements = (form: HTMLElement) => Array.from(form.querySelectorAll<HTMLElement>('[data-group]'))

const inputsOf = (group: HTMLElement) => Array.from(group.querySelectorAll('input'))

function optionsOf(group: HTMLElement): SelectedOption[] {
  const groupId = group.dataset.group ?? ''
  return inputsOf(group)
    .map((input) =>
      input.type === 'number'
        ? { groupId, optionId: input.dataset.option ?? '', quantity: readUnits(input) }
        : { groupId, optionId: input.value, quantity: readUnitsOf(input) },
    )
    .filter(({ quantity }) => quantity > 0)
}

function showGroup(element: HTMLElement, { min, max }: OptionGroup, variantId: string | undefined, triedToAdd: boolean): void {
  const units = unitsOf(optionsOf(element))
  const errors: Record<string, boolean> = { missing: triedToAdd && units < min, excess: units > max }
  for (const input of inputsOf(element)) {
    if (input.type === 'checkbox') input.disabled = !input.checked && units >= max
    if (input.type === 'number') showUnits(input, units < max)
  }
  for (const limits of element.querySelectorAll<HTMLElement>('.limits')) {
    limits.hidden = limits.dataset.size !== undefined && limits.dataset.size !== variantId
    const counter = limits.querySelector('.units')
    counter?.toggleAttribute('hidden', units < min)
    if (counter) limits.querySelector('.required')?.toggleAttribute('hidden', units >= min)
    for (const total of limits.querySelectorAll('.units span')) write(total, String(units))
    for (const excess of limits.querySelectorAll('.excess-units')) write(excess, String(units - max))
    for (const error of limits.querySelectorAll<HTMLElement>('[data-error]')) error.hidden = !errors[error.dataset.error ?? '']
  }
  element.classList.toggle('invalid', Object.values(errors).includes(true))
}

function goToFirstError(form: HTMLElement): void {
  const group = form.querySelector('.group.invalid')
  const controls = Array.from(group?.querySelectorAll<HTMLInputElement | HTMLButtonElement>('input, button') ?? [])
  group?.scrollIntoView({ block: 'start' })
  controls.find((control) => !control.disabled && control.offsetParent)?.focus({ preventScroll: true })
}
