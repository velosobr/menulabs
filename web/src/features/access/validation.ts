import { texts } from '@/core/texts'

export function emailError(email: string) {
  if (email.trim() === '') return texts.access.errors.emailMissing
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim()) ? undefined : texts.access.errors.email
}
