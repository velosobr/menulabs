import { session } from '@/core/session/session'
import { texts } from '@/core/texts'
import { Button } from '@/core/ui/Button'
import { Snackbar } from '@/core/ui/feedback'
import { useSubmission } from '../useSubmission'

export function SignOutButton() {
  const { busy, error, submit, clearError } = useSubmission(session.signOut)
  return (
    <>
      <Button variant="outline" compact icon="log-out" busy={busy} onClick={submit}>
        {texts.access.signOut.submit}
      </Button>
      <Snackbar
        message={error ? { text: texts.access.signOut.failed, action: { label: texts.common.tryAgain, onClick: submit } } : null}
        onClose={clearError}
      />
    </>
  )
}
