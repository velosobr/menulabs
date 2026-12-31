import { cleanup, configure } from '@testing-library/react'
import { afterAll, afterEach, beforeAll } from 'vitest'
import { session } from './core/session/session'
import { restartFakeBff } from './mocks/handlers'
import { server } from './mocks/server'

// jsdom does not implement it.
if (typeof Element !== 'undefined') Element.prototype.scrollIntoView = () => {}

configure({ asyncUtilTimeout: 5000 })

beforeAll(() => server.listen({ onUnhandledFrame: 'error' }))
afterEach(() => {
  cleanup()
  server.resetHandlers()
  restartFakeBff()
  session.recheck()
})
afterAll(() => server.close())
