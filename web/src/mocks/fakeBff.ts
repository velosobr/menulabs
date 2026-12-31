import account from '../../../api-contract/examples/account.json' with { type: 'json' }
import registration from '../../../api-contract/examples/register-request.json' with { type: 'json' }
import reset from '../../../api-contract/examples/reset-password-request.json' with { type: 'json' }

export interface FakeRequest {
  method: string
  path: string
  body?: unknown
  accessToken?: string
  refreshToken?: string
}

export interface FakeResponse {
  status: number
  body?: unknown
  retryAfterSeconds?: number
  /** A string sets the cookie, and null deletes it. */
  refreshCookie?: string | null
}

export interface FakeAccount {
  name: string
  email: string
  password: string
  stores: { id: string; name: string; role: string }[]
}

interface Session {
  account: FakeAccount
  lastUsedToken?: string
}

const attemptsBeforePause = 5
const pauseSeconds = 300
const commonPasswords = ['12345678', 'password', 'senha123']

const contractAccount: FakeAccount = { ...account.value, password: registration.value.password }

export function createFakeBff(seeds: FakeAccount[] = [contractAccount]) {
  const accounts = new Map(seeds.map((seed) => [seed.email, { ...seed }]))
  const sessions = new Set<Session>()
  const accessTokens = new Map<string, Session>()
  const refreshTokens = new Map<string, { session: Session; previous?: string }>()
  const resetTokens = new Map([[reset.value.token, seeds[0]?.email]])
  const wrongAttempts = new Map<string, number>()
  let lastToken = 0

  const newToken = (kind: string) => `fake-${kind}-${++lastToken}`

  const problem = (status: number, code: string, errors?: { code: string; path: string }[]): FakeResponse => ({
    status,
    body: { status, title: code, code, ...(errors && { errors }) },
  })

  function issue(session: Session, status: number, previous?: string): FakeResponse {
    const accessToken = newToken('access')
    const refreshToken = newToken('refresh')
    accessTokens.set(accessToken, session)
    refreshTokens.set(refreshToken, { session, previous })
    return { status, body: { accessToken, expiresInSeconds: 900, refreshToken: null }, refreshCookie: refreshToken }
  }

  function open(owner: FakeAccount, status: number) {
    const session: Session = { account: owner }
    sessions.add(session)
    return issue(session, status)
  }

  const passwordProblem = (password: string, path: string) => {
    if (password.length < 8 || password.length > 128) return problem(400, 'VALIDATION_FAILED', [{ code: 'INVALID_FIELD', path }])
    if (commonPasswords.includes(password.toLowerCase())) return problem(400, 'VALIDATION_FAILED', [{ code: 'PASSWORD_TOO_COMMON', path }])
  }

  function register({ name, email, password }: Record<string, string>) {
    if (!name || !email?.includes('@')) return problem(400, 'VALIDATION_FAILED', [{ code: 'INVALID_FIELD', path: name ? 'email' : 'name' }])
    const refused = passwordProblem(password ?? '', 'password')
    if (refused) return refused
    if (accounts.has(email.toLowerCase())) return problem(409, 'EMAIL_UNAVAILABLE')
    const created = { name, email: email.toLowerCase(), password: password!, stores: [] }
    accounts.set(created.email, created)
    return open(created, 201)
  }

  function signIn({ email = '', password }: Record<string, string>) {
    const key = email.toLowerCase()
    const wrong = wrongAttempts.get(key) ?? 0
    if (wrong >= attemptsBeforePause) return { ...problem(429, 'TOO_MANY_REQUESTS'), retryAfterSeconds: pauseSeconds }
    const owner = accounts.get(key)
    if (!owner || owner.password !== password) {
      wrongAttempts.set(key, wrong + 1)
      return problem(422, 'INVALID_CREDENTIALS')
    }
    wrongAttempts.delete(key)
    return open(owner, 200)
  }

  function refresh(token: string | undefined): FakeResponse {
    const refused = { ...problem(401, 'UNAUTHORIZED'), refreshCookie: null }
    const stored = token === undefined ? undefined : refreshTokens.get(token)
    if (!token || !stored || !sessions.has(stored.session)) return refused
    const { session, previous } = stored
    if (token !== session.lastUsedToken && previous !== session.lastUsedToken) {
      sessions.delete(session)
      return refused
    }
    session.lastUsedToken = token
    return issue(session, 200, token)
  }

  function signOut(token: string | undefined): FakeResponse {
    const stored = token === undefined ? undefined : refreshTokens.get(token)
    if (stored) sessions.delete(stored.session)
    return { status: 204, refreshCookie: null }
  }

  function resetPassword({ token = '', newPassword = '' }: Record<string, string>): FakeResponse {
    const refused = passwordProblem(newPassword, 'newPassword')
    if (refused) return refused
    const owner = accounts.get(resetTokens.get(token) ?? '')
    if (!owner) return problem(422, 'RESET_TOKEN_INVALID')
    resetTokens.delete(token)
    owner.password = newPassword
    for (const session of sessions) if (session.account === owner) sessions.delete(session)
    return { status: 204 }
  }

  function readAccount(accessToken: string | undefined): FakeResponse {
    const session = accessTokens.get(accessToken ?? '')
    if (!session || !sessions.has(session)) return problem(401, 'UNAUTHORIZED')
    const { name, email, stores } = session.account
    return { status: 200, body: { id: `user-${email}`, name, email, stores } }
  }

  function answer({ method, path, body, accessToken, refreshToken }: FakeRequest): FakeResponse {
    const fields = (body ?? {}) as Record<string, string>
    switch (`${method} ${path}`) {
      case 'POST /auth/registrations':
        return register(fields)
      case 'POST /auth/sessions':
        return signIn(fields)
      case 'POST /auth/refresh':
        return refresh(refreshToken)
      case 'POST /auth/sign-out':
        return signOut(refreshToken)
      case 'POST /auth/password-reset-requests':
        return { status: 202 }
      case 'POST /auth/password-resets':
        return resetPassword(fields)
      case 'GET /account':
        return readAccount(accessToken)
      default:
        return problem(404, 'NOT_FOUND')
    }
  }

  return {
    answer,
    expireAccess: () => accessTokens.clear(),
    endSessions: () => sessions.clear(),
  }
}

export type FakeBff = ReturnType<typeof createFakeBff>
