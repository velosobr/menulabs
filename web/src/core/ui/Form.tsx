import { type ComponentProps, useEffect, useRef, useState } from 'react'

type FormProps = Omit<ComponentProps<'form'>, 'onSubmit' | 'noValidate'> & { onSubmit: () => void; failure?: unknown }

export function Form({ onSubmit, failure, ...props }: FormProps) {
  const form = useRef<HTMLFormElement>(null)
  const [attempts, setAttempts] = useState(0)

  useEffect(() => {
    if (attempts > 0) focusFirstError(form.current)
  }, [attempts])

  useEffect(() => {
    if (failure) focusFirstError(form.current)
  }, [failure])

  return (
    <form
      ref={form}
      noValidate
      onSubmit={(event) => {
        event.preventDefault()
        onSubmit()
        setAttempts((count) => count + 1)
      }}
      {...props}
    />
  )
}

function focusFirstError(form: HTMLFormElement | null) {
  form?.querySelector<HTMLElement>('[aria-invalid="true"]')?.focus()
}
