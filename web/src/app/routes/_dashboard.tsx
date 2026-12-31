import { createFileRoute, Outlet } from '@tanstack/react-router'
import { SignOutButton } from '@/features/access/components/SignOutButton'
import { PageError } from '../PageError'
import { ProvisionalShell } from '../ProvisionalShell'
import { requireSession } from '../sessionGuards'

export const Route = createFileRoute('/_dashboard')({
  beforeLoad: requireSession,
  component: () => (
    <ProvisionalShell action={<SignOutButton />}>
      <Outlet />
    </ProvisionalShell>
  ),
  errorComponent: (props) => (
    <ProvisionalShell>
      <PageError {...props} />
    </ProvisionalShell>
  ),
})
