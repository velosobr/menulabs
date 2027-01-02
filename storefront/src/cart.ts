import { MAX_QUANTITY, type OrderItem } from '../../rules-ts/order-price.ts'

const PREFIX = 'menulabs-cart:'
const NOTES_PREFIX = 'menulabs-notes:'
const VERSION = 1
const MAX_AGE_MS = 7 * 24 * 60 * 60 * 1000

/** An `OrderRequestItem` of the contract. */
export interface ChosenItem extends OrderItem {
  note?: string
}

export interface NewLine {
  item: ChosenItem
  /** The price that the customer saw. */
  unitPrice: number
  /** By `product`, `variant`, or the group and the option. */
  names: Record<string, string>
}

export interface CartLine extends NewLine {
  id: string
  /** With no `item.note`, the note is lost. */
  hasNote: boolean
}

interface Browser {
  local: () => Storage
  session: () => Storage
  now: () => number
}

export type Cart = ReturnType<typeof cartOf>

const browser: Browser = { local: () => localStorage, session: () => sessionStorage, now: () => Date.now() }

export const cartKeyOf = (store: string) => PREFIX + store

export function cartOf(store: string, { local, session, now }: Browser = browser) {
  const read = (): CartLine[] => {
    try {
      const saved = parse(local().getItem(cartKeyOf(store)), now())
      const notes = saved ? readNotes(session().getItem(NOTES_PREFIX + store)) : {}
      return (saved ?? []).map((line) => {
        const note = line.hasNote ? notes[line.id] : undefined
        return note ? { ...line, item: { ...line.item, note } } : line
      })
    } catch {
      return []
    }
  }

  const change = (edit: (lines: CartLine[]) => CartLine[]): boolean => {
    const lines = edit(read())
    const notes = Object.fromEntries(lines.flatMap(({ id, item }) => (item.note ? [[id, item.note]] : [])))
    const withoutNotes = lines.map((line) => ({ ...line, item: { ...line.item, note: undefined } }))
    try {
      write(session(), NOTES_PREFIX + store, Object.keys(notes).length > 0 && notes)
      write(local(), cartKeyOf(store), lines.length > 0 && { version: VERSION, savedAt: now(), lines: withoutNotes })
      return true
    } catch {
      return false
    }
  }

  return {
    read,
    /** `false` when the browser does not keep it, here and in the other changes. */
    add: (line: NewLine) => change((lines) => place(lines, lineOf(line, crypto.randomUUID()), lines.length)),
    replace: (id: string, line: NewLine) =>
      change((lines) => {
        const index = lines.findIndex((other) => other.id === id)
        return place(lines.filter((other) => other.id !== id), lineOf(line, id), index < 0 ? lines.length : index)
      }),
    setQuantity: (id: string, quantity: number) =>
      change((lines) => lines.map((line) => (line.id === id ? withQuantity(line, Math.min(Math.max(quantity, 1), MAX_QUANTITY)) : line))),
    remove: (...ids: string[]) => change((lines) => lines.filter((line) => !ids.includes(line.id))),
    restore: (line: CartLine, index: number) => change((lines) => place(lines, line, index)),
    acceptPrices: (prices: Map<string, number>) =>
      change((lines) => lines.map((line) => ({ ...line, unitPrice: prices.get(line.id) ?? line.unitPrice }))),
  }
}

export function removeOldCarts({ local, now }: Pick<Browser, 'local' | 'now'> = browser): void {
  try {
    const storage = local()
    const keys = Array.from({ length: storage.length }, (_, index) => storage.key(index) ?? '')
    for (const key of keys) {
      if (key.startsWith(PREFIX) && !parse(storage.getItem(key), now())) storage.removeItem(key)
    }
  } catch {
    return
  }
}

const lineOf = (line: NewLine, id: string): CartLine => ({ ...line, id, hasNote: Boolean(line.item.note) })

const withQuantity = (line: CartLine, quantity: number): CartLine => ({ ...line, item: { ...line.item, quantity } })

function place(lines: CartLine[], added: CartLine, index: number): CartLine[] {
  const twin = lines.find((line) => line.item.quantity < MAX_QUANTITY && isSame(line, added))
  if (!twin) return [...lines.slice(0, index), added, ...lines.slice(index)]
  const total = twin.item.quantity + added.item.quantity
  const joined = lines.map((line) => (line === twin ? withQuantity(twin, Math.min(total, MAX_QUANTITY)) : line))
  return total > MAX_QUANTITY ? place(joined, withQuantity(added, total - MAX_QUANTITY), index) : joined
}

function isSame(one: CartLine, other: CartLine): boolean {
  const isLost = ({ hasNote, item }: CartLine) => hasNote && !item.note
  return !isLost(one) && !isLost(other) && choiceOf(one.item) === choiceOf(other.item)
}

const choiceOf = ({ productId, variantId, options, note }: ChosenItem) =>
  JSON.stringify([productId, variantId ?? '', note ?? '', ...options.map(({ groupId, optionId, quantity }) => JSON.stringify([groupId, optionId, quantity])).sort()])

function write(storage: Storage, key: string, content: unknown): void {
  if (content) storage.setItem(key, JSON.stringify(content))
  else storage.removeItem(key)
}

const isObject = (value: unknown): value is Record<string, unknown> => typeof value === 'object' && value !== null && !Array.isArray(value)
const isText = (value: unknown) => typeof value === 'string'
const isUnits = (value: unknown) => Number.isInteger(value) && Number(value) >= 1 && Number(value) <= MAX_QUANTITY

const isOption = (value: unknown) => isObject(value) && isText(value.groupId) && isText(value.optionId) && isUnits(value.quantity)

const isItem = (value: unknown) =>
  isObject(value) &&
  isText(value.productId) &&
  (value.variantId === undefined || isText(value.variantId)) &&
  isUnits(value.quantity) &&
  Array.isArray(value.options) &&
  value.options.every(isOption)

const isLine = (value: unknown): value is CartLine =>
  isObject(value) &&
  isText(value.id) &&
  Number.isInteger(value.unitPrice) &&
  typeof value.hasNote === 'boolean' &&
  isObject(value.names) &&
  Object.values(value.names).every(isText) &&
  isItem(value.item)

function parse(text: string | null, now: number): CartLine[] | undefined {
  try {
    const saved: unknown = JSON.parse(text ?? 'null')
    if (!isObject(saved) || saved.version !== VERSION || !Array.isArray(saved.lines) || !saved.lines.every(isLine)) return undefined
    return typeof saved.savedAt === 'number' && now - saved.savedAt <= MAX_AGE_MS ? saved.lines : undefined
  } catch {
    return undefined
  }
}

function readNotes(text: string | null): Record<string, string> {
  try {
    const notes: unknown = JSON.parse(text ?? 'null')
    return isObject(notes) ? (Object.fromEntries(Object.entries(notes).filter(([, note]) => isText(note))) as Record<string, string>) : {}
  } catch {
    return {}
  }
}
