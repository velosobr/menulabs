type Failure = 'offline' | 'unconfirmed' | 'refused'

interface Problem {
  errors?: { path?: string }[]
}

const MAX_WAIT_MS = 15_000

function phoneOf(typed: string): string | undefined {
  const digits = typed.replace(/\D/g, '').replace(/^55(?=\d{11}$)/, '')
  return /^[1-9]{2}9\d{8}$/.test(digits) ? `+55${digits}` : undefined
}

function markField(input: HTMLInputElement, isValid: boolean): void {
  if (isValid) input.removeAttribute('aria-invalid')
  else input.setAttribute('aria-invalid', 'true')
  const field = input.closest('.field')
  field?.querySelector('.error')?.toggleAttribute('hidden', isValid)
  field?.querySelector('.hint')?.toggleAttribute('hidden', !isValid)
}

function showConfirmation(orderNumber: number): void {
  const confirmation = document.getElementById('confirmation')
  document.getElementById('order-number')?.append(String(orderNumber))
  document.getElementById('checkout')?.setAttribute('hidden', '')
  confirmation?.removeAttribute('hidden')
  window.scrollTo(0, 0)
  confirmation?.querySelector('h1')?.focus()
}

export function sendOrders(form: HTMLFormElement): void {
  const name = form.elements.namedItem('name') as HTMLInputElement
  const phone = form.elements.namedItem('phone') as HTMLInputElement
  const button = form.querySelector<HTMLButtonElement>('.send button')
  const idempotencyKey = crypto.randomUUID()
  let isSending = false

  const markFields = (invalid: HTMLInputElement[]) => {
    for (const input of [name, phone]) markField(input, !invalid.includes(input))
    invalid[0]?.focus()
  }

  const showFailure = (failure?: Failure) => {
    for (const notice of form.querySelectorAll<HTMLElement>('[data-failure]')) {
      notice.hidden = notice.dataset.failure !== failure
      if (!notice.hidden) notice.focus()
    }
  }

  const setSending = (sending: boolean) => {
    isSending = sending
    form.toggleAttribute('data-sending', sending)
    button?.setAttribute('aria-busy', String(sending))
  }

  const post = (customer: { name: string; phone: string }) =>
    fetch(form.action, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'Idempotency-Key': idempotencyKey },
      body: JSON.stringify({
        items: [{ productId: form.dataset.productId, options: [], quantity: 1 }],
        fulfillment: 'PICKUP',
        payment: { method: 'CARD' },
        expectedTotal: Number(form.dataset.total),
        customer,
      }),
      signal: AbortSignal.timeout(MAX_WAIT_MS),
    })

  const handleRefusal = async (response: Response) => {
    const problem: Problem = await response.json().catch(() => ({}))
    const refused = [name, phone].filter((input) => problem.errors?.some(({ path }) => path === `customer.${input.name}`))
    if (refused.length > 0) markFields(refused)
    else showFailure('refused')
  }

  const send = async () => {
    const customer = { name: name.value.trim(), phone: phoneOf(phone.value) }
    markFields([...(customer.name ? [] : [name]), ...(customer.phone ? [] : [phone])])
    if (!customer.name || !customer.phone) return

    button?.focus()
    showFailure()
    setSending(true)
    try {
      const response = await post({ name: customer.name, phone: customer.phone })
      if (response.ok) {
        showConfirmation((await response.json()).number)
        form.reset()
      } else if (response.status < 500) await handleRefusal(response)
      else showFailure('unconfirmed')
    } catch (error) {
      showFailure(error instanceof DOMException && error.name === 'TimeoutError' ? 'unconfirmed' : 'offline')
    } finally {
      setSending(false)
    }
  }

  form.addEventListener('submit', (event) => {
    event.preventDefault()
    if (!isSending) void send()
  })
  for (const submit of form.querySelectorAll('button')) submit.disabled = false
}
