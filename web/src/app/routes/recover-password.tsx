import { createFileRoute } from '@tanstack/react-router'
import { RecoverPasswordScreen } from '@/features/access/components/RecoverPasswordScreen'

export const Route = createFileRoute('/recover-password')({ component: RecoverPasswordScreen })
