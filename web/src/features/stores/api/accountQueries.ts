import { queryOptions } from '@tanstack/react-query'
import type * as z from 'zod'
import { zAccount } from '@/core/api/generated/zod.gen'
import { requestJson } from '@/core/api/requestJson'

export type StoreMembership = z.infer<typeof zAccount>['stores'][number]

export const accountQueryOptions = queryOptions({
  queryKey: ['account'],
  queryFn: ({ signal }) => requestJson('/account', zAccount, { signal }),
})
