import { useNavigate } from '@tanstack/react-router'
import { useState } from 'react'
import { session } from '@/core/session/session'
import { texts } from '@/core/texts'
import { Button } from '@/core/ui/Button'
import { Form } from '@/core/ui/Form'
import { GatePage } from '@/core/ui/layout'
import { isFailure } from '../failures'
import { useSubmission } from '../useSubmission'
import { newPasswordError, refusedFields } from '../validation'
import { FailureNotice } from './FailureNotice'
import { ButtonRoute } from './links'
import { NewPasswordField } from './NewPasswordField'

export function ResetPasswordScreen({ token }: { token: string | null }) {
  const navigate = useNavigate()
  const [password, setPassword] = useState('')
  const [checked, setChecked] = useState(false)
  const { busy, error, submit, clearError } = useSubmission(async () => {
    await session.resetPassword({ token: token ?? '', newPassword: password })
    await navigate({ to: '/sign-in', replace: true, state: { notice: 'password-changed' } })
  })
  const { title, text, password: label, submit: save, failed, expired } = texts.access.reset
  const refused = refusedFields(error).newPassword

  if (!token || isFailure(error, 'RESET_TOKEN_INVALID')) {
    return (
      <GatePage title={expired.title} text={expired.text}>
        <ButtonRoute to="/recover-password">{expired.askAgain}</ButtonRoute>
      </GatePage>
    )
  }
  return (
    <GatePage title={title} text={text} notice={error && !refused ? <FailureNotice error={error} title={failed} /> : undefined}>
      <Form
        onSubmit={() => {
          setChecked(true)
          if (!newPasswordError(password)) void submit()
        }}
        failure={error}
        className="grid grid-cols-1 gap-4"
      >
        <NewPasswordField
          label={label}
          name="new-password"
          value={password}
          onChange={(event) => {
            setPassword(event.target.value)
            clearError()
          }}
          error={checked ? (newPasswordError(password) ?? refused) : undefined}
        />
        <Button type="submit" busy={busy}>
          {save}
        </Button>
      </Form>
    </GatePage>
  )
}
