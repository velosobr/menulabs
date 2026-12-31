import type { ComponentProps } from 'react'
import { texts } from '@/core/texts'
import { PasswordField } from '@/core/ui/fields'
import { passwordMinLength } from '../validation'

export function NewPasswordField(props: Omit<ComponentProps<typeof PasswordField>, 'help' | 'autoComplete' | 'minLength'>) {
  return <PasswordField help={texts.access.passwordHelp} autoComplete="new-password" minLength={passwordMinLength} {...props} />
}
