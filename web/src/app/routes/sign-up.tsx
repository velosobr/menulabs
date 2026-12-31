import { createFileRoute } from '@tanstack/react-router'
import { SignUpScreen } from '@/features/access/components/SignUpScreen'
import { leaveWhenSignedIn } from '../sessionGuards'

export const Route = createFileRoute('/sign-up')({
  beforeLoad: leaveWhenSignedIn,
  component: SignUpScreen,
})
