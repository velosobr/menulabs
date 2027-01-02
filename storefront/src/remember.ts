const PREFIX = 'menulabs-customer:'
const MAX_AGE_MS = 90 * 24 * 60 * 60 * 1000
const PERSON = ['name', 'phone']
const ADDRESS = ['neighborhood', 'street', 'number', 'complement', 'reference']

type Fields = Record<string, string>

function parse(text: string | null, now: number): Fields | undefined {
  try {
    const saved = JSON.parse(text ?? 'null') as { savedAt?: unknown; fields?: unknown } | null
    if (typeof saved?.savedAt !== 'number' || now - saved.savedAt > MAX_AGE_MS || typeof saved.fields !== 'object' || saved.fields === null) return undefined
    return Object.fromEntries(Object.entries(saved.fields).filter(([name, value]) => [...PERSON, ...ADDRESS].includes(name) && typeof value === 'string'))
  } catch {
    return undefined
  }
}

/** Removes what a customer asked to remember, in any store, more than 90 days ago. */
export function forgetOldCustomers(now = Date.now()): void {
  try {
    for (const key of Object.keys(localStorage)) {
      if (key.startsWith(PREFIX) && !parse(localStorage.getItem(key), now)) localStorage.removeItem(key)
    }
  } catch {
    return
  }
}

/** The name, the phone and the address, only in this store, and only when the customer asks. */
export function rememberCustomer(form: HTMLFormElement, store: string) {
  const option = form.querySelector<HTMLInputElement>('#remember')
  const notice = form.querySelector<HTMLElement>('#remembered')
  const inputOf = (name: string) => form.querySelector<HTMLInputElement | HTMLSelectElement>(`#${name}`)
  const read = () => parse(localStorage.getItem(PREFIX + store), Date.now())

  const forget = () => {
    localStorage.removeItem(PREFIX + store)
    notice?.toggleAttribute('hidden', true)
  }

  option?.addEventListener('change', () => {
    if (!option.checked) forget()
  })
  notice?.querySelector('button')?.addEventListener('click', () => {
    forget()
    for (const name of [...PERSON, ...ADDRESS]) {
      const input = inputOf(name)
      if (input) input.value = ''
    }
    if (option) option.checked = false
    inputOf('name')?.focus()
    form.dispatchEvent(new Event('input'))
  })

  return {
    fill: () => {
      const remembered = read()
      if (!remembered || !option) return
      for (const [name, value] of Object.entries(remembered)) {
        const input = inputOf(name)
        if (input instanceof HTMLSelectElement && !Array.from(input.options).some((area) => area.value === value)) continue
        if (input) input.value = value
      }
      option.checked = true
      notice?.toggleAttribute('hidden', false)
    },
    /** For an order that the store has. A pickup keeps the address that was already there. */
    keep: (isDelivery: boolean) => {
      if (!option?.checked) return forget()
      const typed = (names: string[]) => Object.fromEntries(names.flatMap((name) => (inputOf(name)?.value.trim() ? [[name, inputOf(name)?.value.trim() ?? '']] : [])))
      const before = Object.entries(read() ?? {}).filter(([name]) => ADDRESS.includes(name))
      const fields = { ...typed(PERSON), ...(isDelivery ? typed(ADDRESS) : Object.fromEntries(before)) }
      try {
        localStorage.setItem(PREFIX + store, JSON.stringify({ savedAt: Date.now(), fields }))
      } catch {
        return
      }
    },
  }
}
