import type { QueryClient } from '@tanstack/react-query'
import { createRootRouteWithContext, Outlet } from '@tanstack/react-router'
import symbolUrl from '../../../../design/symbol.svg'
import { NotFoundPage } from '../NotFoundPage'

export const Route = createRootRouteWithContext<{ queryClient: QueryClient }>()({
  component: Shell,
  notFoundComponent: NotFoundPage,
})

function Shell() {
  return (
    <>
      <header className="flex items-center gap-2 border-b border-border-divider bg-surface-raised px-4 py-3 text-title font-bold">
        <img src={symbolUrl} alt="" className="size-6" />
        MenuLabs
      </header>
      <main className="px-4 py-5">
        <Outlet />
      </main>
    </>
  )
}
