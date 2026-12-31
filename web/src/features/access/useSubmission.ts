import { useRef, useState } from 'react'

export function useSubmission(send: () => Promise<unknown>) {
  const sending = useRef(false)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<unknown>()

  async function submit() {
    if (sending.current) return
    sending.current = true
    setBusy(true)
    setError(undefined)
    try {
      await send()
    } catch (failure) {
      sending.current = false
      setBusy(false)
      setError(failure)
    }
  }

  return { busy, error, submit, clearError: () => setError(undefined) }
}
