import { createFileRoute } from '@tanstack/react-router'
import { accountQueryOptions } from '@/features/stores/api/accountQueries'
import { StoresRoot } from '@/features/stores/components/StoresScreen'

export const Route = createFileRoute('/_dashboard/')({
  loader: ({ context }) => context.queryClient.ensureQueryData(accountQueryOptions),
  component: StoresRoot,
})
