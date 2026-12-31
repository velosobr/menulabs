import { cartKeyOf, cartOf } from './cart'
import { moneyFormat } from './money'
import { write } from './text'

export function followCart(store: string, show: () => void): void {
  window.addEventListener('storage', ({ key }) => {
    if (key === null || key === cartKeyOf(store)) show()
  })
  window.addEventListener('pageshow', ({ persisted }) => {
    if (persisted) show()
  })
  show()
}

export function showCartBar(bar: HTMLElement): void {
  const store = bar.dataset.store ?? ''
  const cart = cartOf(store)
  const format = moneyFormat(bar.dataset.currency)
  const show = () => {
    const lines = cart.read()
    const units = lines.reduce((total, { item }) => total + item.quantity, 0)
    const price = lines.reduce((total, { item, unitPrice }) => total + item.quantity * unitPrice, 0)
    for (const count of bar.querySelectorAll('.count')) write(count, String(units))
    for (const total of bar.querySelectorAll('.amount')) write(total, format(price))
    bar.hidden = lines.length === 0
  }
  followCart(store, show)
}
