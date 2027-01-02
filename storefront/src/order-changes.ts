import { feeOf, type OrderSettings } from '../../rules-ts/order-price.ts'
import { ask } from './dialog'
import { isAvailable, nameOf, type Row } from './menu'
import type { Entered } from './order-form'
import { fromTemplate } from './text'

/** What the customer saw and did not refuse. The price of each line is in the cart. */
export interface Seen {
  lines: Set<string>
  settings: OrderSettings
}

interface Current {
  rows: Row[]
  settings: OrderSettings
  entered: Entered
  total: number
}

export const seenIn = (rows: Row[], settings: OrderSettings): Seen => ({ lines: new Set(rows.filter(isAvailable).map(({ line }) => line.id)), settings })

/** `true` when the order is what the customer saw, or when they accept what changed. */
export async function acceptsChanges({ rows, settings, entered, total }: Current, seen: Seen, format: (value: number) => string): Promise<boolean> {
  const choice = { items: [], ...entered }
  const fee = feeOf(choice, settings) ?? 0
  const feeBefore = feeOf(choice, seen.settings) ?? fee
  const known = rows.filter(({ line }) => seen.lines.has(line.id))
  const before = known.reduce((sum, { line }) => sum + line.unitPrice * line.item.quantity, 0) + feeBefore
  const ended = known.filter((row) => !isAvailable(row))
  if (before === total && ended.length === 0) return true

  const changed = known.filter(isAvailable).filter(({ line, unitPrice }) => unitPrice !== line.unitPrice)
  const [only, ...others] = [
    ...(ended.length > 0 ? [{ template: ended.length === 1 ? 'one-ended-template' : 'many-ended-template', names: ended.map(nameOf).join(', '), difference: 0 }] : []),
    ...changed.map(({ line, unitPrice, ...row }) => {
      const difference = (unitPrice - line.unitPrice) * line.item.quantity
      return { template: difference > 0 ? 'went-up-template' : 'went-down-template', names: nameOf({ line, ...row }), difference }
    }),
    ...(fee === feeBefore ? [] : [{ template: 'fee-changed-template', names: '', difference: 0 }]),
  ]
  const reason = only && others.length === 0 ? fromTemplate(only.template, { names: only.names, difference: format(Math.abs(only.difference)) }) : fromTemplate('many-changes-template', {})
  return ask('total-dialog-template', { total: format(total), before: format(before), reason: reason.textContent ?? '' })
}
