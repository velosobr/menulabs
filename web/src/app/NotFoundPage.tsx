import { createLink } from '@tanstack/react-router'
import { texts } from '@/core/texts'
import { ButtonLink } from '@/core/ui/Button'
import { ScreenMessage } from '@/core/ui/feedback'

const RouteButton = createLink(ButtonLink)

export function NotFoundPage() {
  return (
    <>
      <title>{texts.common.pageTitle(texts.pages.notFound.title)}</title>
      <ScreenMessage heading="h1" title={texts.pages.notFound.title} action={<RouteButton to="/">{texts.pages.notFound.goHome}</RouteButton>}>
        {texts.pages.notFound.message}
      </ScreenMessage>
    </>
  )
}
