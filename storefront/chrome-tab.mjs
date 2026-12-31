import { setTimeout as wait } from 'node:timers/promises'

async function browserAddress(devtools) {
  for (let attempt = 0; ; attempt++) {
    try {
      return (await (await fetch(`${devtools}/json/version`)).json()).webSocketDebuggerUrl
    } catch (error) {
      if (attempt === 20) throw new Error('Chrome did not answer. Open it on the phone, finish its first screens, and keep it visible.', { cause: error })
      await wait(500)
    }
  }
}

async function connect(devtools) {
  const socket = new WebSocket(await browserAddress(devtools))
  await new Promise((resolve, reject) => {
    socket.addEventListener('open', resolve, { once: true })
    socket.addEventListener('error', () => reject(new Error('Chrome did not accept the connection')), { once: true })
  })
  return socket
}

/** Opens a tab and speaks only to it. Playwright would attach to every tab of the person. */
export async function openTab(devtools) {
  const socket = await connect(devtools)
  const answers = new Map()
  const listeners = new Map()
  let lastId = 0
  let sessionId
  socket.addEventListener('message', ({ data }) => {
    const { id, error, result, method, params } = JSON.parse(data)
    if (!id) {
      const listener = listeners.get(method)
      if (typeof listener === 'function') listener(params)
      return
    }
    const { resolve, reject } = answers.get(id)
    answers.delete(id)
    if (error) reject(new Error(error.message))
    else resolve(result)
  })
  socket.addEventListener('close', () => answers.forEach(({ reject }) => reject(new Error('Chrome closed the connection'))))

  const send = (method, params = {}) =>
    new Promise((resolve, reject) => {
      answers.set(++lastId, { resolve, reject })
      socket.send(JSON.stringify({ id: lastId, method, params, sessionId }))
    })
  const { targetId } = await send('Target.createTarget', { url: 'about:blank' })
  sessionId = (await send('Target.attachToTarget', { targetId, flatten: true })).sessionId

  return {
    send,
    on: (event, listener) => listeners.set(event, listener),
    evaluate: async (expression) => {
      const { result, exceptionDetails } = await send('Runtime.evaluate', { expression, returnByValue: true })
      if (exceptionDetails) throw new Error(exceptionDetails.exception?.description ?? exceptionDetails.text)
      return result.value
    },
    close: async () => {
      sessionId = undefined
      await send('Target.closeTarget', { targetId })
      socket.close()
    },
  }
}
