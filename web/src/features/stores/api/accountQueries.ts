import { queryOptions } from '@tanstack/react-query'
import type * as z from 'zod'
import { zAccount } from '@/core/api/generated/zod.gen'
import { session } from '@/core/session/session'

export type StoreMembership = z.infer<typeof zAccount>['stores'][number]

export const accountQueryOptions = queryOptions({
  queryKey: ['account'],
  queryFn: ({ signal }) => session.request('/account', zAccount, { signal }),
})
