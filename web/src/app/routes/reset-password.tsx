import { createFileRoute, useLocation, useNavigate } from '@tanstack/react-router'
import { useEffect, useState } from 'react'
import { ResetPasswordScreen } from '@/features/access/components/ResetPasswordScreen'

export const Route = createFileRoute('/reset-password')({ component: ResetPasswordRoute })

const tokenIn = (hash: string) => new URLSearchParams(hash).get('token')

function ResetPasswordRoute() {
  const linkToken = useLocation({ select: ({ hash }) => tokenIn(hash) })
  const [token, setToken] = useState(linkToken)
  const navigate = useNavigate()

  if (linkToken && linkToken !== token) setToken(linkToken)

  useEffect(() => {
    if (linkToken) void navigate({ to: '/reset-password', replace: true })
  }, [linkToken, navigate])

  return <ResetPasswordScreen key={token} token={token} />
}
