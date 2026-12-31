import type { QueryClient } from '@tanstack/react-query'
import { createRootRouteWithContext } from '@tanstack/react-router'
import { NotFoundPage } from '../NotFoundPage'
import { PageError } from '../PageError'
import { ProvisionalShell } from '../ProvisionalShell'

export const Route = createRootRouteWithContext<{ queryClient: QueryClient }>()({
  notFoundComponent: () => (
    <ProvisionalShell>
      <NotFoundPage />
    </ProvisionalShell>
  ),
  errorComponent: (props) => (
    <ProvisionalShell>
      <PageError {...props} />
    </ProvisionalShell>
  ),
})
