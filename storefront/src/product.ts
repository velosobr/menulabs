import { groupsOf, priceProduct, priceSoFar, unitsOf, type OptionGroup, type Product, type SelectedOption } from '../../rules-ts/product-price.ts'
import { addUnits, readUnits, showUnits } from './steppers'

/** What `item-ready` carries. `item` is an `OrderRequestItem` of the contract. */
export interface ReadyItem {
  item: { productId: string; variantId?: string; options: SelectedOption[]; quantity: number; note?: string }
  unitPrice: number
}

export function assembleProduct(form: HTMLFormElement): void {
  const product = JSON.parse(form.dataset.product ?? '') as Product
  const currency = new Intl.NumberFormat(document.documentElement.lang, { style: 'currency', currency: form.dataset.currency })
  const minorUnits = 10 ** (currency.resolvedOptions().maximumFractionDigits ?? 2)
  const quantity = form.elements.namedItem('quantity') as HTMLInputElement
  const note = form.elements.namedItem('note') as HTMLTextAreaElement
  const button = form.querySelector<HTMLButtonElement>('.add-bar .button')
  let triedToAdd = false

  const readSelection = () => ({
    variantId: form.querySelector<HTMLInputElement>('[name=variant]:checked')?.value,
    options: groupElements(form).flatMap(optionsOf),
  })

  const update = () => {
    const selection = readSelection()
    const groups = groupsOf(product, selection.variantId)
    for (const element of groupElements(form)) {
      const group = groups.find(({ id }) => id === element.dataset.group)
      if (group) showGroup(element, group, selection.variantId, triedToAdd)
    }

    const unitPrice = priceSoFar(product, selection) ?? 0
    const isKnown = unitPrice > 0 || 'unitPrice' in priceProduct(product, selection)
    const price = isKnown ? currency.format((unitPrice * readUnits(quantity)) / minorUnits) : ''
    for (const element of form.querySelectorAll('.price')) write(element, price)
    showUnits(quantity, readUnits(quantity) < Number(quantity.max))
    const length = form.querySelector('#note-length span')
    if (length) write(length, String(note.value.length))
  }

  const add = () => {
    const { variantId, options } = readSelection()
    const result = priceProduct(product, { variantId, options })
    triedToAdd = !('unitPrice' in result)
    update()
    if (!('unitPrice' in result)) return goToFirstError(form)

    const typed = note.value.trim()
    const item = { productId: product.id, ...(variantId && { variantId }), options, quantity: readUnits(quantity), ...(typed && { note: typed }) }
    const detail: ReadyItem = { item, unitPrice: result.unitPrice }
    // TODO(site-cart): keep the item and open the cart. Until then, nothing listens to this event.
    form.dispatchEvent(new CustomEvent('item-ready', { detail, bubbles: true }))
  }

  form.addEventListener('change', update)
  note.addEventListener('input', update)
  form.addEventListener('click', ({ target }) => {
    const step = (target as Element).closest<HTMLElement>('[data-step]')
    if (!step || step.getAttribute('aria-disabled') === 'true') return
    addUnits(step, Number(step.dataset.step))
    update()
  })
  form.addEventListener('submit', (event) => {
    event.preventDefault()
    add()
  })
  // The browser can bring back the choices of an earlier visit after this script runs.
  window.addEventListener('pageshow', update)
  update()
  if (button) button.disabled = !product.available || button.classList.contains('unavailable')
}

const groupElements = (form: HTMLElement) => Array.from(form.querySelectorAll<HTMLElement>('[data-group]'))

const inputsOf = (group: HTMLElement) => Array.from(group.querySelectorAll('input'))

function optionsOf(group: HTMLElement): SelectedOption[] {
  const groupId = group.dataset.group ?? ''
  return inputsOf(group)
    .map((input) =>
      input.type === 'number'
        ? { groupId, optionId: input.dataset.option ?? '', quantity: readUnits(input) }
        : { groupId, optionId: input.value, quantity: input.checked ? 1 : 0 },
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

function write(element: Element, text: string): void {
  if (element.textContent !== text) element.textContent = text
}
