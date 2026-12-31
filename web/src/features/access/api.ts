import * as z from 'zod'
import { postJson } from '@/core/api/requestJson'

export const requestPasswordReset = (email: string) => postJson('/auth/password-reset-requests', { email }, z.undefined())
