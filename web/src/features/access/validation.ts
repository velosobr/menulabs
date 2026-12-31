import { ApiError } from '@/core/api/ApiError'
import { texts } from '@/core/texts'

const { errors } = texts.access

export const passwordMinLength = 8
const passwordMaxLength = 128

export function emailError(email: string) {
  if (email.trim() === '') return errors.emailMissing
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim()) ? undefined : errors.email
}

export function newPasswordError(password: string) {
  if (password.length < passwordMinLength) return errors.passwordShort
  return password.length > passwordMaxLength ? errors.passwordLong : undefined
}

const refusals: Record<string, string> = {
  name: errors.nameMissing,
  email: errors.email,
  password: errors.passwordShort,
  newPassword: errors.passwordShort,
}

export function refusedFields(error: unknown): Record<string, string | undefined> {
  const fields = error instanceof ApiError ? error.fields : []
  return Object.fromEntries(
    fields.flatMap(({ code, path = '' }) => (path in refusals ? [[path, code === 'PASSWORD_TOO_COMMON' ? errors.passwordCommon : refusals[path]]] : [])),
  )
}
