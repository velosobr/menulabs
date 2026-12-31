import type { QueryClient } from '@tanstack/react-query'
import { createRootRouteWithContext, Outlet } from '@tanstack/react-router'
import { Logo } from '@/core/ui/Logo'
import { NotFoundPage } from '../NotFoundPage'

export const Route = createRootRouteWithContext<{ queryClient: QueryClient }>()({
  component: Shell,
  notFoundComponent: NotFoundPage,
})

function Shell() {
  return (
    <>
      <header className="border-b border-border-divider bg-surface-raised px-4 py-3">
        <Logo />
      </header>
      <main className="px-4 py-5">
        <Outlet />
      </main>
    </>
  )
}
