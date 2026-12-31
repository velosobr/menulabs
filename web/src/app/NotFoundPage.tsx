import { Link } from '@tanstack/react-router'
import { texts } from '@/core/texts'

export function NotFoundPage() {
  return (
    <>
      <title>{texts.common.pageTitle(texts.pages.notFound.title)}</title>
      <h1 className="text-display font-bold">{texts.pages.notFound.title}</h1>
      <p className="mt-2">{texts.pages.notFound.message}</p>
      <Link to="/" className="mt-4 inline-flex min-h-touch items-center font-semibold text-action-background underline">
        {texts.pages.notFound.goHome}
      </Link>
    </>
  )
}
