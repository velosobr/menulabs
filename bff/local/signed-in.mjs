// Opens the local BFF at another port, already signed in as the owner of the sample stores.
// TODO(app-auth): remove when the app and its test sign in.
import http from 'node:http'
import { fileURLToPath } from 'node:url'

const owner = { email: 'dono@example.com', password: 'example-password', refreshTokenDelivery: 'BODY' }
const renewalMs = 5 * 60 * 1000

export async function signIn(bff) {
  const send = async (path, body) => {
    const answer = await fetch(`${bff}/api/auth/${path}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    })
    return { status: answer.status, body: await answer.json() }
  }
  let answer = await send('sessions', owner)
  if (answer.status === 422) answer = await send('registrations', { name: 'Dono de Exemplo', ...owner })
  if (answer.status >= 300) throw new Error(`The BFF refused to sign in, with status ${answer.status}`)

  const session = { accessToken: answer.body.accessToken }
  let { refreshToken } = answer.body
  const renewal = setInterval(async () => {
    try {
      const renewed = await send('refresh', { refreshToken })
      if (renewed.status !== 200) return console.error(`The session was not renewed, with status ${renewed.status}`)
      session.accessToken = renewed.body.accessToken
      refreshToken = renewed.body.refreshToken
    } catch {
      console.error('The BFF did not answer the renewal')
    }
  }, renewalMs)
  renewal.unref()
  return session
}

export function openSignedIn(bff, session) {
  const { hostname, port } = new URL(bff)
  return http.createServer((incoming, outgoing) => {
    const headers = { ...incoming.headers }
    if (incoming.url.startsWith('/api/stores/')) headers.authorization = `Bearer ${session.accessToken}`
    const request = http.request({ hostname, port, method: incoming.method, path: incoming.url, headers }, (answer) => {
      outgoing.writeHead(answer.statusCode, answer.headers)
      outgoing.flushHeaders()
      answer.pipe(outgoing)
      answer.on('error', () => outgoing.destroy())
    })
    request.on('error', () => outgoing.destroy())
    outgoing.on('close', () => request.destroy())
    incoming.pipe(request)
  })
}

if (process.argv[1] === fileURLToPath(import.meta.url)) {
  const bff = process.env.MENULABS_BFF_URL ?? 'http://127.0.0.1:8081'
  if (!['localhost', '127.0.0.1'].includes(new URL(bff).hostname)) throw new Error('Only a BFF on this computer is accepted')
  const port = Number(process.env.MENULABS_SIGNED_IN_PORT ?? 8083)
  openSignedIn(bff, await signIn(bff)).listen(port, '127.0.0.1', () => console.log(`Signed in at http://127.0.0.1:${port}`))
}
