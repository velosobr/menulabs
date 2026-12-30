import { readFileSync, readdirSync, realpathSync } from 'node:fs'
import { createServer } from 'node:http'
import { fileURLToPath } from 'node:url'

const read = path => JSON.parse(readFileSync(new URL(path, import.meta.url), 'utf8'))
const contract = read('dist/openapi.json')

const problems = readdirSync(new URL('examples', import.meta.url))
  .filter(name => name.startsWith('problem-'))
  .map(name => read(`examples/${name}`).value)

const resolve = node => (node?.$ref ? node.$ref.slice(2).split('/').reduce((found, key) => found[key], contract) : node)

const operations = Object.entries(contract.paths).flatMap(([path, methods]) =>
  Object.entries(methods).filter(([, { responses }]) => responses).map(([method, { responses }]) => {
    const status = Object.keys(responses).find(code => code.startsWith('2'))
    const [type, content] = Object.entries(resolve(responses[status]).content ?? {})[0] ?? ['application/json']
    const examples = content?.examples ?? {}
    return {
      method: method.toUpperCase(),
      path: new RegExp(`^/api${path.replace(/\{\w+\}/g, '[^/]+')}$`),
      answer: { status: Number(status), type, body: resolve(Object.values(examples)[0])?.value },
    }
  }))

export const createStub = problemCode => {
  const problem = code => problems.find(example => example.code === code)
  const failure = problem(problemCode)
  if (problemCode && !failure) throw new Error(`No example of ${problemCode}`)

  return createServer((request, response) => {
    const { pathname } = new URL(request.url, 'http://stub')
    const operation = operations.find(({ method, path }) => method === request.method && path.test(pathname))
    const error = failure ?? (operation ? null : problem('NOT_FOUND'))
    const { status, body, type } = error ? { status: error.status, body: error, type: 'application/json' } : operation.answer
    console.log(status, request.method, pathname, request.headers['client-version'] ?? '')
    response.writeHead(status, { 'Content-Type': type })
    if (type === 'text/event-stream') response.write(body)
    else response.end(JSON.stringify(body))
  })
}

if (realpathSync(process.argv[1]) === fileURLToPath(import.meta.url)) {
  createStub(process.argv[2]).listen(8081, '127.0.0.1', () => console.log('http://localhost:8081/api'))
}
