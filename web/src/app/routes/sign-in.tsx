import { createFileRoute, useLocation } from '@tanstack/react-router'
import { SignInScreen } from '@/features/access/components/SignInScreen'
import { leaveWhenSignedIn } from '../sessionGuards'

export const Route = createFileRoute('/sign-in')({
  beforeLoad: leaveWhenSignedIn,
  component: SignInRoute,
})

function SignInRoute() {
  const notice = useLocation({ select: ({ state }) => state.notice })
  return <SignInScreen notice={notice} />
}
