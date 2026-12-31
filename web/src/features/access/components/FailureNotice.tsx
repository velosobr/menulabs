import { texts } from '@/core/texts'
import { Notice } from '@/core/ui/feedback'
import { failureThatRevealsNothing, isFailure } from '../failures'

export function FailureNotice({ error, title }: { error: unknown; title: string }) {
  if (isFailure(error, 'TOO_MANY_REQUESTS')) {
    const minutes = error.retryAfterSeconds && Math.ceil(error.retryAfterSeconds / 60)
    return (
      <Notice tone="warning" title={texts.access.paused.title(minutes)}>
        {texts.access.paused.text}
      </Notice>
    )
  }
  return (
    <Notice tone="error" title={title}>
      {failureThatRevealsNothing(error)}
    </Notice>
  )
}
