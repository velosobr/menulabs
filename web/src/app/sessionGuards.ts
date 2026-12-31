import { type ParsedLocation, redirect } from '@tanstack/react-router'
import { session } from '@/core/session/session'

declare module '@tanstack/react-router' {
  interface HistoryState {
    returnTo?: string
    notice?: 'session-ended' | 'password-changed'
  }
}

interface GuardContext {
  location: ParsedLocation
}

export function internalPath(address: unknown) {
  if (typeof address !== 'string' || !URL.canParse(address, location.origin)) return '/'
  const { origin, pathname } = new URL(address, location.origin)
  return address.startsWith('/') && origin === location.origin && !pathname.startsWith('//') ? address : '/'
}

export async function requireSession({ location }: GuardContext) {
  if (await session.isActive()) return
  const reason = session.endReason()
  throw redirect({
    to: '/sign-in',
    replace: true,
    state: {
      returnTo: reason === 'signed-out' ? undefined : location.href,
      notice: reason === 'expired' ? 'session-ended' : undefined,
    },
  })
}

export async function leaveWhenSignedIn({ location }: GuardContext) {
  if (await session.isActive().catch(() => false)) throw redirect({ href: internalPath(location.state.returnTo), replace: true })
}
