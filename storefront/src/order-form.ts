import type { OrderDraft } from '../../rules-ts/order-price.ts'
import { partOf } from './menu'
import { parseMoney } from './money'
import { fromTemplate, write } from './text'

/** What the customer chose and typed, in the format of a `PlaceOrderRequest` of the contract. */
export interface Entered extends Pick<OrderDraft, 'fulfillment' | 'neighborhoodId' | 'payment'> {
  address?: Record<string, string>
  customer: { name: string; phone: string }
}

/** The field of the page where the problem of each path of the contract appears, in the order of the page. */
const FIELDS: Record<string, string> = {
  neighborhoodId: 'neighborhood',
  'address.neighborhood': 'neighborhood',
  'address.street': 'street',
  'address.number': 'number',
  'address.complement': 'complement',
  'address.reference': 'reference',
  'customer.name': 'name',
  'customer.phone': 'phone',
  'payment.changeFor': 'change',
}

function phoneOf(typed: string): string | undefined {
  const digits = typed.replace(/\D/g, '').replace(/^55(?=\d{11}$)/, '')
  return /^[1-9]{2}9\d{8}$/.test(digits) ? `+55${digits}` : undefined
}

export function orderForm(form: HTMLFormElement) {
  const errors = partOf('field-errors')
  const notices = partOf('order-notices')
  const missingNeighborhood = form.querySelector('#neighborhood-message .error span')?.textContent ?? ''
  /** The neighborhood that was chosen, and that the store left. */
  let gone: string | undefined
  const inputOf = (name: string) => form.querySelector<HTMLInputElement | HTMLSelectElement>(`#${name}`)
  const textOf = (name: string) => inputOf(name)?.value.trim() ?? ''

  const readAddress = (): Record<string, string> => {
    const names = ['street', 'number', 'complement', 'reference', ...(inputOf('neighborhood') instanceof HTMLInputElement ? ['neighborhood'] : [])]
    return Object.fromEntries(names.map((name) => [name, textOf(name)]).filter(([, text]) => text))
  }

  const read = (): { entered: Entered; missing: string[] } => {
    const choices = new FormData(form)
    const fulfillment = choices.get('fulfillment') as Entered['fulfillment']
    const method = String(choices.get('payment'))
    const isDelivery = fulfillment === 'DELIVERY'
    const hasList = inputOf('neighborhood') instanceof HTMLSelectElement
    const address = readAddress()
    const phone = phoneOf(textOf('phone'))
    const typedChange = method === 'CASH' ? textOf('change') : ''
    const changeFor = parseMoney(typedChange, form.dataset.currency)
    const missing = {
      'address.neighborhood': isDelivery && !hasList && !address.neighborhood,
      'address.street': isDelivery && !address.street,
      'address.number': isDelivery && !address.number,
      'customer.name': !textOf('name'),
      'customer.phone': !phone,
      'payment.changeFor': typedChange !== '' && changeFor === undefined,
    }
    return {
      entered: {
        fulfillment,
        ...(isDelivery && hasList && textOf('neighborhood') && { neighborhoodId: textOf('neighborhood') }),
        ...(isDelivery && { address }),
        payment: { method, ...(changeFor !== undefined && { changeFor }) },
        customer: { name: textOf('name'), phone: phone ?? '' },
      },
      missing: Object.entries(missing).flatMap(([path, isMissing]) => (isMissing ? [path] : [])),
    }
  }

  /** Shows the problems of these paths, and says whether there is a field for any of them. */
  const showErrors = (paths: string[]): boolean => {
    const wrong = new Set(paths.map((path) => FIELDS[path]))
    if (gone !== undefined && wrong.size === 1 && wrong.has('neighborhood')) {
      showErrors([])
      showGone(true)
      document.getElementById('order-notices')?.focus()
      return true
    }
    const fields = [...new Set(Object.values(FIELDS))].filter((name) => {
      const input = inputOf(name)
      if (input) mark(input, !wrong.has(name))
      return input && wrong.has(name)
    })
    errors.show(fields.length > 0 ? [summaryOf(fields)] : [])
    if (fields.length > 0) document.getElementById('field-errors')?.focus()
    return fields.length > 0
  }

  const summaryOf = (fields: string[]) => {
    const summary = fromTemplate(fields.length === 1 ? 'one-error-template' : 'many-errors-template', { count: String(fields.length) })
    const links = fields.map((field) => fromTemplate('error-link-template', { field, label: form.querySelector(`label[for="${field}"]`)?.textContent ?? '' }))
    summary.querySelector('ul')?.append(...links)
    return summary
  }

  const showGone = (isWrong: boolean) => {
    const neighborhood = inputOf('neighborhood')
    const error = form.querySelector('#neighborhood-message .error span')
    if (error) write(error, gone === undefined ? missingNeighborhood : fromTemplate('gone-error-template', {}).textContent ?? '')
    if (neighborhood) mark(neighborhood, !isWrong)
    notices.show(gone === undefined || new FormData(form).get('fulfillment') === 'PICKUP' ? [] : [fromTemplate('gone-template', { name: gone })])
  }

  const loseNeighborhood = (name: string) => {
    const list = inputOf('neighborhood')
    if (!(list instanceof HTMLSelectElement)) return
    gone = name
    list.querySelector('[data-gone]')?.remove()
    const option = new Option(name, '', true, true)
    option.dataset.gone = ''
    list.append(option)
    showGone(true)
  }

  /** What it returns runs after the page changes, and chooses the same neighborhood again. */
  const keep = () => {
    const before = inputOf('neighborhood')
    const { value, name } = before instanceof HTMLSelectElement ? chosenIn(before) : { value: '', name: '' }
    return () => {
      const after = inputOf('neighborhood')
      if (!(after instanceof HTMLSelectElement) || after === before) return
      if (gone !== undefined) loseNeighborhood(gone)
      else if (value && !Array.from(after.options).some((option) => option.value === value)) loseNeighborhood(name)
      else after.value = value
    }
  }

  /** For when the server refuses a neighborhood that is still in the list. */
  const refuseNeighborhood = () => {
    const list = inputOf('neighborhood')
    if (!(list instanceof HTMLSelectElement) || gone !== undefined) return
    const { name } = chosenIn(list)
    list.selectedOptions[0]?.remove()
    loseNeighborhood(name)
  }

  const showNotice = (template: string, values: Record<string, string>) => {
    notices.show([fromTemplate(template, values)])
    document.getElementById('order-notices')?.focus()
  }
  const clearNotices = () => showGone(gone !== undefined)

  form.addEventListener('input', ({ target }) => {
    if (gone === undefined) return
    if (target !== inputOf('neighborhood')) return showGone(true)
    gone = undefined
    inputOf('neighborhood')?.querySelector('[data-gone]')?.remove()
    showGone(false)
  })
  form.addEventListener('click', (event) => {
    if ((event.target as Element).closest('#pickup-instead')) {
      const pickup = form.querySelector<HTMLInputElement>('input[type=radio][value=PICKUP]')
      pickup?.click()
      pickup?.focus()
    }
    const link = (event.target as Element).closest('#field-errors a')
    if (!link) return
    event.preventDefault()
    inputOf(link.getAttribute('href')?.slice(1) ?? '')?.focus()
  })

  return { read, showErrors, keep, refuseNeighborhood, showNotice, clearNotices }
}

const chosenIn = (list: HTMLSelectElement) => ({ value: list.value, name: list.selectedOptions[0]?.textContent ?? '' })

function mark(input: Element, isValid: boolean): void {
  if (isValid) input.removeAttribute('aria-invalid')
  else input.setAttribute('aria-invalid', 'true')
  const field = input.closest('.field')
  field?.querySelector('.error')?.toggleAttribute('hidden', isValid)
  field?.querySelector('.hint')?.toggleAttribute('hidden', !isValid)
}
