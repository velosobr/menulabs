import assert from 'node:assert/strict'
import { once } from 'node:events'
import { readFileSync } from 'node:fs'
import { test } from 'node:test'
import { createStub } from './stub.mjs'

const example = name => JSON.parse(readFileSync(new URL(`examples/${name}.json`, import.meta.url))).value

async function request(context, method, path, problemCode) {
  const server = createStub(problemCode).listen(0, '127.0.0.1')
  context.after(() => {
    server.close()
    server.closeAllConnections()
  })
  await once(server, 'listening')
  return fetch(`http://127.0.0.1:${server.address().port}/api${path}`, { method })
}

async function ask(...args) {
  const response = await request(...args)
  const text = await response.text()
  return { status: response.status, body: text && JSON.parse(text) }
}

test('answers with the first example of the operation', async context => {
  assert.deepEqual(await ask(context, 'GET', '/account'), { status: 200, body: example('account') })
})

test('fills the parameters of the path and follows references', async context => {
  const { status, body } = await ask(context, 'PUT', '/stores/store-1/orders/order-1/status')

  assert.equal(status, 200)
  assert.equal(typeof body.status, 'string')
})

test('answers an operation without a body', async context => {
  assert.deepEqual(await ask(context, 'DELETE', '/stores/store-1/categories/category-1'), { status: 204, body: '' })
})

test('fails when the contract does not have the operation', async context => {
  assert.deepEqual(await ask(context, 'GET', '/nothing'), { status: 404, body: example('problem-not-found') })
})

test('fails every request with the chosen problem', async context => {
  const { status, body } = await ask(context, 'GET', '/account', 'APP_UPDATE_REQUIRED')

  assert.deepEqual([status, body.code], [410, 'APP_UPDATE_REQUIRED'])
})

test('keeps the live channel open after the example', async context => {
  const response = await request(context, 'GET', '/stores/store-1/order-changes/stream?after=11')
  const { value, done } = await response.body.getReader().read()

  assert.equal(response.headers.get('content-type'), 'text/event-stream')
  assert.equal(new TextDecoder().decode(value), example('order-changes-stream'))
  assert.equal(done, false)
})
