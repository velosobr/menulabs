import { priceProduct, type Product, type SelectedOption } from '../../rules-ts/product-price.ts'

export function followChoices(form: HTMLFormElement): void {
  const product = JSON.parse(form.dataset.product ?? '') as Product
  const price = form.querySelector('output')
  const currency = new Intl.NumberFormat(document.documentElement.lang, { style: 'currency', currency: form.dataset.currency })
  const minorUnits = 10 ** (currency.resolvedOptions().maximumFractionDigits ?? 2)
  const groups = Array.from(form.querySelectorAll<HTMLElement>('[data-group]'))

  const update = () => {
    const data = new FormData(form)
    const options: SelectedOption[] = product.groups.flatMap(({ id }) =>
      data.getAll(`group-${id}`).map((optionId) => ({ groupId: id, optionId: String(optionId), quantity: 1 })),
    )
    for (const group of groups) {
      limitChoices(group, product.groups.find(({ id }) => id === group.dataset.group)?.max ?? 0)
    }
    const result = priceProduct(product, { variantId: data.get('variant')?.toString(), options })
    if (price && 'unitPrice' in result) write(price, currency.format(result.unitPrice / minorUnits))
  }

  form.addEventListener('change', update)
  // The browser can bring back the choices of an earlier visit after this script runs.
  window.addEventListener('pageshow', update)
  update()
}

function limitChoices(group: HTMLElement, maximum: number): void {
  const inputs = Array.from(group.querySelectorAll('input'))
  const chosen = inputs.filter(({ checked }) => checked).length
  for (const input of inputs) {
    input.disabled = input.hasAttribute('data-sold-out') || (!input.checked && chosen >= maximum)
  }
  const count = group.querySelector('.count')
  if (count) write(count, String(chosen))
}

function write(element: Element, text: string): void {
  if (element.textContent !== text) element.textContent = text
}
