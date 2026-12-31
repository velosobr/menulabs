import * as z from 'zod'
import { ApiError } from '../api/ApiError'
import type { RegisterRequest, ResetPasswordRequest, SignInRequest } from '../api/generated'
import { zSession } from '../api/generated/zod.gen'
import { postJson, requestJson } from '../api/requestJson'

export type EndReason = 'absent' | 'signed-out' | 'expired'

type State =
  | { status: 'unknown' }
  | { status: 'active'; accessToken: string }
  | { status: 'ended'; reason: EndReason }

type Change = 'signed-in' | Exclude<EndReason, 'absent'>

const name = 'menulabs-session'
const lockTimeoutMs = 15_000

const isUnauthorized = (error: unknown) => error instanceof ApiError && error.code === 'UNAUTHORIZED'

async function oneAtATimeInTheBrowser<T>(action: () => Promise<T>): Promise<T> {
  // Browsers only have it on https and localhost.
  if (!('locks' in navigator)) return action()
  try {
    return (await navigator.locks.request(name, { signal: AbortSignal.timeout(lockTimeoutMs) }, action)) as T
  } catch (cause) {
    if (cause instanceof DOMException && cause.name === 'TimeoutError') throw new ApiError('NETWORK', { cause })
    throw cause
  }
}

export function createSession() {
  let state: State = { status: 'unknown' }
  let renewal: Promise<void> | undefined
  const listeners = new Set<() => void>()
  const otherTabs = new BroadcastChannel(name)

  function become(next: State) {
    state = next
    for (const listener of listeners) listener()
  }

  function change(next: State, reason: Change) {
    otherTabs.postMessage(reason)
    become(next)
  }

  const end = (reason: Exclude<EndReason, 'absent'>) => change({ status: 'ended', reason }, reason)

  const recheck = () => become({ status: 'unknown' })

  otherTabs.onmessage = ({ data }: MessageEvent<Change>) => {
    if (data === 'signed-in') recheck()
    else if (state.status !== 'ended') become({ status: 'ended', reason: data })
  }

  async function refresh(asked: State) {
    if (state !== asked) return
    try {
      const { accessToken } = await postJson('/auth/refresh', {}, zSession)
      state = { status: 'active', accessToken }
    } catch (error) {
      if (!isUnauthorized(error)) throw error
      if (asked.status === 'active') end('expired')
      else state = { status: 'ended', reason: 'absent' }
    }
  }

  function renew() {
    const asked = state
    renewal ??= oneAtATimeInTheBrowser(() => refresh(asked)).finally(() => {
      renewal = undefined
    })
    return renewal
  }

  async function settled() {
    while (state.status === 'unknown') await renew()
    return state
  }

  async function active() {
    const found = await settled()
    if (found.status !== 'active') throw new ApiError('UNAUTHORIZED')
    return found
  }

  async function request<T>(path: string, schema: z.ZodType<T>, init: RequestInit = {}): Promise<T> {
    const send = (accessToken: string) => {
      const headers = new Headers(init.headers)
      headers.set('Authorization', `Bearer ${accessToken}`)
      return requestJson(path, schema, { ...init, headers })
    }

    const used = await active()
    try {
      return await send(used.accessToken)
    } catch (error) {
      if (!isUnauthorized(error)) throw error
      if (state === used) await renew()
    }

    const renewed = await active()
    try {
      return await send(renewed.accessToken)
    } catch (error) {
      if (isUnauthorized(error) && state === renewed) end('expired')
      throw error
    }
  }

  const open = (path: string, body: object) =>
    oneAtATimeInTheBrowser(async () => {
      const { accessToken } = await postJson(path, { ...body, refreshTokenDelivery: 'COOKIE' }, zSession)
      change({ status: 'active', accessToken }, 'signed-in')
    })

  return {
    isActive: async () => (await settled()).status === 'active',
    request,
    recheck,
    endReason: () => (state.status === 'ended' ? state.reason : undefined),
    signIn: (credentials: Omit<SignInRequest, 'refreshTokenDelivery'>) => open('/auth/sessions', credentials),
    register: (person: Omit<RegisterRequest, 'refreshTokenDelivery'>) => open('/auth/registrations', person),
    signOut: () =>
      oneAtATimeInTheBrowser(async () => {
        await postJson('/auth/sign-out', {}, z.undefined())
        end('signed-out')
      }),
    async resetPassword(reset: ResetPasswordRequest) {
      await postJson('/auth/password-resets', reset, z.undefined())
      end('signed-out')
    },
    subscribe(listener: () => void) {
      listeners.add(listener)
      return () => void listeners.delete(listener)
    },
  }
}

export const session = createSession()
