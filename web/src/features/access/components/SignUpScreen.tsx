import { useNavigate } from '@tanstack/react-router'
import { useState } from 'react'
import { session } from '@/core/session/session'
import { texts } from '@/core/texts'
import { Button } from '@/core/ui/Button'
import { Notice } from '@/core/ui/feedback'
import { TextField } from '@/core/ui/fields'
import { Form } from '@/core/ui/Form'
import { GatePage } from '@/core/ui/layout'
import { isFailure } from '../failures'
import { useSubmission } from '../useSubmission'
import { emailError, newPasswordError, refusedFields } from '../validation'
import { FailureNotice } from './FailureNotice'
import { TextRoute } from './links'
import { NewPasswordField } from './NewPasswordField'

export function SignUpScreen() {
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [checked, setChecked] = useState(false)
  const { busy, error, submit, clearError } = useSubmission(() => session.register({ name: name.trim(), email: email.trim(), password }))

  const typed = {
    name: name.trim() === '' ? texts.access.errors.nameMissing : undefined,
    email: emailError(email),
    password: newPasswordError(password),
  }
  const refused = refusedFields(error)
  const errors: Record<string, string | undefined> = checked ? { ...typed, ...refused } : {}

  function change(setValue: (value: string) => void, value: string) {
    setValue(value)
    clearError()
  }

  function send() {
    setChecked(true)
    if (!typed.name && !typed.email && !typed.password) void submit()
  }

  return (
    <GatePage
      title={texts.access.signUp.title}
      text={texts.access.signUp.text}
      notice={Object.keys(refused).length === 0 && error ? <Refusal error={error} /> : undefined}
      footer={
        <>
          {texts.access.signUp.hasAccount} <TextRoute to="/sign-in">{texts.access.signIn.title}</TextRoute>
        </>
      }
    >
      <Form onSubmit={send} failure={error} className="grid grid-cols-1 gap-4">
        <TextField
          label={texts.access.name}
          name="name"
          autoComplete="name"
          maxLength={80}
          value={name}
          onChange={(event) => change(setName, event.target.value)}
          error={errors.name}
        />
        <TextField
          label={texts.access.email}
          type="email"
          name="email"
          autoComplete="username"
          value={email}
          onChange={(event) => change(setEmail, event.target.value)}
          error={errors.email}
        />
        <NewPasswordField
          label={texts.access.password}
          name="password"
          value={password}
          onChange={(event) => change(setPassword, event.target.value)}
          error={errors.password}
        />
        <Button type="submit" busy={busy}>
          {texts.access.signUp.submit}
        </Button>
      </Form>
    </GatePage>
  )
}

function Refusal({ error }: { error: unknown }) {
  const navigate = useNavigate()
  const { unavailable, failed } = texts.access.signUp
  if (!isFailure(error, 'EMAIL_UNAVAILABLE')) return <FailureNotice error={error} title={failed} />
  return (
    <Notice
      tone="warning"
      title={unavailable.title}
      action={{ label: texts.access.signIn.title, onClick: () => void navigate({ to: '/sign-in' }) }}
    >
      {unavailable.text}
    </Notice>
  )
}
