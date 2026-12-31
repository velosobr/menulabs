import { type ErrorComponentProps, useRouter } from '@tanstack/react-router'
import { errorMessage } from '@/core/api/errorMessage'
import { texts } from '@/core/texts'

export function PageError({ error }: ErrorComponentProps) {
  const router = useRouter()
  return (
    <div role="alert">
      <title>{texts.common.pageTitle(texts.pages.failure.pageTitle)}</title>
      <h1 className="text-display font-bold">{texts.pages.failure.title}</h1>
      <p className="mt-2">{errorMessage(error)}</p>
      <button
        type="button"
        onClick={() => router.invalidate()}
        className="mt-4 min-h-touch cursor-pointer rounded-control bg-action-background px-4 font-semibold text-action-text active:bg-action-pressed"
      >
        {texts.common.tryAgain}
      </button>
    </div>
  )
}
