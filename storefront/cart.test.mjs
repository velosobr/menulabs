import assert from 'node:assert/strict'
import { describe, test } from 'node:test'
import { cartOf, removeOldCarts } from './src/cart.ts'

const DAY = 24 * 60 * 60 * 1000
const START = Date.parse('2026-12-30T20:00:00Z')

class FakeStorage extends Map {
  getItem = (key) => this.get(key) ?? null
  setItem = (key, value) => void this.set(key, value)
  removeItem = (key) => void this.delete(key)
  key = (index) => [...this.keys()][index] ?? null
  get length() {
    return this.size
  }
}

/** A tab has its own session, and shares the rest with the other tabs of the device. */
function openTab(device = new FakeStorage(), clock = { now: START }) {
  const session = new FakeStorage()
  return { device, session, clock, cart: (store = 'brasa-27') => cartOf(store, { local: () => device, session: () => session, now: () => clock.now }) }
}

const option = (optionId, quantity = 1) => ({ groupId: 'adicionais', optionId, quantity })
const burger = (changes = {}) => ({
  item: { productId: 'duplo-bacon', options: [option('cheddar'), option('ovo')], quantity: 1, ...changes },
  unitPrice: 4090,
  names: { product: 'Duplo bacon', 'adicionais cheddar': 'Queijo cheddar', 'adicionais ovo': 'Ovo' },
})
const fries = (quantity = 1) => ({ item: { productId: 'fritas', options: [], quantity }, unitPrice: 1890, names: { product: 'Fritas da casa' } })
const summaryOf = (lines) => lines.map(({ item }) => `${item.quantity} ${item.productId}${item.note ? ` ${item.note}` : ''}`)

describe('cart', () => {
  test('keeps the items after the page closes, in the order in which they were chosen', () => {
    const { device, cart } = openTab()
    cart().add(burger({ variantId: 'duplo' }))
    cart().add(fries(2))

    const [first, second] = openTab(device).cart().read()

    const { id, ...line } = first
    assert.match(id, /^[0-9a-f-]{36}$/)
    assert.deepEqual(line, { ...burger({ variantId: 'duplo' }), hasNote: false })
    assert.equal(second.item.quantity, 2)
  })

  test('of a store never shows the items of another', () => {
    const { cart } = openTab()
    cart('brasa-27').add(burger())
    assert.deepEqual(cart('forno-da-vila').read(), [])

    cart('forno-da-vila').add(fries())
    assert.deepEqual([summaryOf(cart('brasa-27').read()), summaryOf(cart('forno-da-vila').read())], [['1 duplo-bacon'], ['1 fritas']])
  })

  test('receives what each tab adds', () => {
    const { device, cart } = openTab()
    const [one, other] = [cart(), openTab(device).cart()]
    one.read()
    other.read()

    one.add(burger())
    other.add(fries())

    assert.deepEqual(summaryOf(one.read()), ['1 duplo-bacon', '1 fritas'])
  })

  test('lasts 7 days since the last change', () => {
    const { cart, clock } = openTab()
    cart().add(burger())
    clock.now += 6 * DAY
    cart().add(fries())
    clock.now += 7 * DAY
    assert.equal(cart().read().length, 2)

    clock.now += 1
    assert.deepEqual(cart().read(), [])
  })

  test('that is too old leaves the device, and nothing else does', () => {
    const { device, cart, clock } = openTab()
    cart('brasa-27').add(burger())
    device.set('menulabs-cart:quebrada', '{')
    device.set('other', 'value')
    clock.now += 7 * DAY + 1
    cart('forno-da-vila').add(burger())

    removeOldCarts({ local: () => device, now: () => clock.now })

    assert.deepEqual([...device.keys()].toSorted(), ['menulabs-cart:forno-da-vila', 'other'])
  })

  test('that cannot be read is empty, and works again', () => {
    const { device, cart } = openTab()
    cart().add(burger())
    const [key, good] = [...device.entries()][0]
    const change = (edit) => {
      const saved = JSON.parse(good)
      edit(saved)
      return JSON.stringify(saved)
    }
    const broken = [
      '{', 'null', '[]', '"text"',
      change((saved) => (saved.version = 2)),
      change((saved) => delete saved.savedAt),
      change((saved) => (saved.lines[0].item.quantity = 51)),
      change((saved) => (saved.lines[0].item.quantity = '1')),
      change((saved) => (saved.lines[0].item.options[0].quantity = 0)),
      change((saved) => (saved.lines[0].item.options = undefined)),
      change((saved) => (saved.lines[0].unitPrice = null)),
      change((saved) => (saved.lines[0].names = null)),
    ]
    for (const content of broken) {
      device.set(key, content)
      assert.deepEqual(cart().read(), [], content)
      assert.ok(cart().add(fries()))
      assert.deepEqual(summaryOf(cart().read()), ['1 fritas'], content)
    }
  })

  test('says when the browser keeps nothing', () => {
    const blocked = () => {
      throw new Error('SecurityError')
    }
    const cart = cartOf('brasa-27', { local: blocked, session: blocked, now: () => START })

    assert.deepEqual(cart.read(), [])
    assert.equal(cart.add(burger()), false)
  })
})

describe('equal items', () => {
  test('become one line, whatever the order of the options', () => {
    const { cart } = openTab()
    cart().add(burger())
    cart().add(burger({ options: [option('ovo'), option('cheddar')], quantity: 2 }))

    assert.deepEqual(summaryOf(cart().read()), ['3 duplo-bacon'])
  })

  test('are different when the size, an option, its units or the note are different', () => {
    const { cart } = openTab()
    const different = [{}, { variantId: 'duplo' }, { options: [option('cheddar')] }, { options: [option('cheddar', 2), option('ovo')] }, { note: 'sem cebola' }]

    for (const changes of different) cart().add(burger(changes))

    assert.equal(cart().read().length, different.length)
  })

  test('never pass 50 units in a line, and no unit is lost', () => {
    const { cart } = openTab()
    cart().add(fries(30))
    cart().add(fries(30))
    cart().add(fries(45))

    assert.deepEqual(summaryOf(cart().read()), ['50 fritas', '50 fritas', '5 fritas'])
  })

  test('keep the price that the customer saw first', () => {
    const { cart } = openTab()
    cart().add(burger())
    cart().add({ ...burger(), unitPrice: 4290 })

    assert.deepEqual(cart().read().map(({ unitPrice }) => unitPrice), [4090])
  })
})

describe('note', () => {
  test('stays in the tab, and never in what survives it', () => {
    const { device, session, cart } = openTab()
    cart().add(burger({ note: 'sem cebola' }))

    assert.equal(cart().read()[0].item.note, 'sem cebola')
    assert.ok(![...device.entries()].flat().join().includes('cebola'))
    assert.ok([...session.values()].join().includes('cebola'))
  })

  test('that is lost is known, survives the changes of another tab, and is never joined to another item', () => {
    const { device, cart } = openTab()
    cart().add(burger({ note: 'sem cebola' }))
    const other = openTab(device).cart()

    const [line] = other.read()
    assert.deepEqual([line.hasNote, line.item.note], [true, undefined])
    other.setQuantity(line.id, 2)
    other.add(burger())

    assert.deepEqual(summaryOf(other.read()), ['2 duplo-bacon', '1 duplo-bacon'])
    assert.deepEqual(summaryOf(cart().read()), ['2 duplo-bacon sem cebola', '1 duplo-bacon'])
  })

  test('leaves the tab with its item', () => {
    const { session, cart } = openTab()
    cart().add(burger({ note: 'sem cebola' }))
    cart().remove(cart().read()[0].id)

    assert.equal(session.size, 0)
  })
})

describe('change', () => {
  const filled = () => {
    const tab = openTab()
    tab.cart().add(burger({ note: 'sem cebola' }))
    tab.cart().add(fries())
    tab.cart().add(burger())
    return { cart: tab.cart(), ids: tab.cart().read().map(({ id }) => id) }
  }

  test('of the quantity stays from 1 to 50', () => {
    const { cart, ids } = filled()
    for (const [quantity, expected] of [[7, 7], [0, 1], [51, 50]]) {
      cart.setQuantity(ids[1], quantity)
      assert.equal(cart.read()[1].item.quantity, expected)
    }
  })

  test('of an item keeps its line and its place', () => {
    const { cart, ids } = filled()
    cart.replace(ids[1], fries(3))

    assert.deepEqual(cart.read().map(({ id }) => id), ids)
    assert.deepEqual(summaryOf(cart.read()), ['1 duplo-bacon sem cebola', '3 fritas', '1 duplo-bacon'])
  })

  test('that makes two items equal leaves one line', () => {
    const { cart, ids } = filled()
    cart.replace(ids[0], burger())

    assert.deepEqual(summaryOf(cart.read()), ['1 fritas', '2 duplo-bacon'])
  })

  test('of an item that another tab removed adds it', () => {
    const { cart, ids } = filled()
    cart.remove(ids[1])
    cart.replace(ids[1], fries(3))

    assert.deepEqual(summaryOf(cart.read()), ['1 duplo-bacon sem cebola', '1 duplo-bacon', '3 fritas'])
  })

  test('that removes an item can be undone, in the same place and with the note', () => {
    const { cart, ids } = filled()
    const before = cart.read()
    cart.remove(ids[0])
    assert.deepEqual(summaryOf(cart.read()), ['1 fritas', '1 duplo-bacon'])
    cart.restore(before[0], 0)

    assert.deepEqual(cart.read(), before)
  })

  test('of a price is known until the customer accepts it', () => {
    const { cart, ids } = filled()
    cart.acceptPrices(new Map([[ids[1], 2090]]))

    assert.deepEqual(cart.read().map(({ unitPrice }) => unitPrice), [4090, 2090, 4090])
  })
})
