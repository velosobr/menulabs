import { type ErrorComponentProps, useRouter } from '@tanstack/react-router'
import { errorMessage } from '@/core/api/errorMessage'
import { texts } from '@/core/texts'
import { Button } from '@/core/ui/Button'
import { ScreenMessage } from '@/core/ui/feedback'

export function PageError({ error }: ErrorComponentProps) {
  const router = useRouter()
  return (
    <div role="alert">
      <title>{texts.common.pageTitle(texts.pages.failure.pageTitle)}</title>
      <ScreenMessage
        heading="h1"
        icon="cloud-off"
        title={texts.pages.failure.title}
        action={<Button onClick={() => router.invalidate()}>{texts.common.tryAgain}</Button>}
      >
        {errorMessage(error)}
      </ScreenMessage>
    </div>
  )
}
