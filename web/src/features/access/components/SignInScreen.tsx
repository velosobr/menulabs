import { useState } from 'react'
import { session } from '@/core/session/session'
import { texts } from '@/core/texts'
import { Button } from '@/core/ui/Button'
import { Notice } from '@/core/ui/feedback'
import { PasswordField, TextField } from '@/core/ui/fields'
import { Form } from '@/core/ui/Form'
import { GatePage } from '@/core/ui/layout'
import { isFailure } from '../failures'
import { useSubmission } from '../useSubmission'
import { emailError } from '../validation'
import { FailureNotice } from './FailureNotice'
import { ButtonRoute, TextRoute } from './links'

type SignInNotice = keyof typeof texts.access.signIn.notices

export function SignInScreen({ notice }: { notice?: SignInNotice }) {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [checked, setChecked] = useState(false)
  const { busy, error, submit } = useSubmission(() => session.signIn({ email: email.trim(), password }))
  const [firstNotice, setFirstNotice] = useState(notice)

  const errors = {
    email: emailError(email),
    password: password === '' ? texts.access.errors.passwordMissing : undefined,
  }

  function send() {
    setChecked(true)
    if (errors.email || errors.password) return
    setFirstNotice(undefined)
    void submit()
  }

  return (
    <GatePage
      title={texts.access.signIn.title}
      text={texts.access.signIn.text}
      notice={error ? <Refusal error={error} /> : firstNotice && <FirstNotice notice={firstNotice} />}
      footer={
        <>
          {texts.access.signIn.noAccount} <TextRoute to="/sign-up">{texts.access.signUp.title}</TextRoute>
        </>
      }
    >
      <Form onSubmit={send} className="grid grid-cols-1 gap-4">
        <TextField
          label={texts.access.email}
          type="email"
          name="email"
          autoComplete="username"
          value={email}
          onChange={(event) => setEmail(event.target.value)}
          error={checked ? errors.email : undefined}
        />
        <PasswordField
          label={texts.access.password}
          name="password"
          autoComplete="current-password"
          value={password}
          onChange={(event) => setPassword(event.target.value)}
          error={checked ? errors.password : undefined}
        />
        <Button type="submit" busy={busy}>
          {texts.access.signIn.submit}
        </Button>
        <ButtonRoute to="/recover-password" variant="text">
          {texts.access.signIn.forgot}
        </ButtonRoute>
      </Form>
    </GatePage>
  )
}

function FirstNotice({ notice }: { notice: SignInNotice }) {
  const { title, text } = texts.access.signIn.notices[notice]
  return (
    <Notice tone={notice === 'password-changed' ? 'success' : 'info'} title={title}>
      {text}
    </Notice>
  )
}

function Refusal({ error }: { error: unknown }) {
  const { refused, failed } = texts.access.signIn
  if (!isFailure(error, 'INVALID_CREDENTIALS')) return <FailureNotice error={error} title={failed} />
  return (
    <Notice tone="error" title={refused.title}>
      {refused.text}
    </Notice>
  )
}
