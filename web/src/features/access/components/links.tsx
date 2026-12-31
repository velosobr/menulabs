import { createLink } from '@tanstack/react-router'
import type { ComponentProps } from 'react'
import { ButtonLink } from '@/core/ui/Button'

export const ButtonRoute = createLink(ButtonLink)

export const TextRoute = createLink(({ children, ...props }: ComponentProps<'a'>) => (
  <a {...props} className="font-semibold text-action-background underline">
    {children}
  </a>
))
