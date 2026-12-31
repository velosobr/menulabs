import { useState } from 'react'
import { texts } from '@/core/texts'
import { Button } from '@/core/ui/Button'
import { TextField } from '@/core/ui/fields'
import { Form } from '@/core/ui/Form'
import { GatePage } from '@/core/ui/layout'
import { requestPasswordReset } from '../api'
import { useSubmission } from '../useSubmission'
import { emailError } from '../validation'
import { FailureNotice } from './FailureNotice'
import { ButtonRoute, TextRoute } from './links'

export function RecoverPasswordScreen() {
  const [email, setEmail] = useState('')
  const [checked, setChecked] = useState(false)
  const [sentTo, setSentTo] = useState<string>()
  const { busy, error, submit } = useSubmission(async () => {
    await requestPasswordReset(email.trim())
    setSentTo(email.trim())
  })
  const { title, text, submit: send, failed, back, sent } = texts.access.recover

  if (sentTo) {
    return (
      <GatePage title={sent.title} text={sent.text(sentTo)}>
        <ButtonRoute to="/sign-in" variant="secondary">
          {back}
        </ButtonRoute>
      </GatePage>
    )
  }
  return (
    <GatePage
      title={title}
      text={text}
      notice={error ? <FailureNotice error={error} title={failed} /> : undefined}
      footer={<TextRoute to="/sign-in">{back}</TextRoute>}
    >
      <Form
        onSubmit={() => {
          setChecked(true)
          if (!emailError(email)) void submit()
        }}
        className="grid grid-cols-1 gap-4"
      >
        <TextField
          label={texts.access.email}
          type="email"
          name="email"
          autoComplete="username"
          value={email}
          onChange={(event) => setEmail(event.target.value)}
          error={checked ? emailError(email) : undefined}
        />
        <Button type="submit" busy={busy}>
          {send}
        </Button>
      </Form>
    </GatePage>
  )
}
