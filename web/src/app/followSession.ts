import type { QueryClient } from '@tanstack/react-query'
import { session } from '@/core/session/session'
import type { createAppRouter } from './router'

export function followSession(router: ReturnType<typeof createAppRouter>, queryClient: QueryClient) {
  const unsubscribe = session.subscribe(() => {
    queryClient.clear()
    void router.invalidate()
  })
  const recheckRestoredPage = ({ persisted }: PageTransitionEvent) => {
    if (persisted) session.recheck()
  }
  window.addEventListener('pageshow', recheckRestoredPage)
  return () => {
    unsubscribe()
    window.removeEventListener('pageshow', recheckRestoredPage)
  }
}
