import { readFileSync, writeFileSync } from 'node:fs'
import { createRequire } from 'node:module'

const swagger = file => readFileSync(createRequire(import.meta.url).resolve(`swagger-ui-dist/${file}`), 'utf8')
const inScript = text => text.replaceAll('</script', '<\\/script')
const contract = readFileSync(new URL('dist/openapi.json', import.meta.url), 'utf8')

const page = `<!doctype html>
<html lang="en">
<meta charset="utf-8">
<meta name="viewport" content="width=device-width">
<title>MenuLabs client API</title>
<style>${swagger('swagger-ui.css')}</style>
<div id="docs"></div>
<script>${inScript(swagger('swagger-ui-bundle.js'))}</script>
<script>
SwaggerUIBundle({ dom_id: '#docs', spec: ${contract.replaceAll('<', '\\u003c')}, supportedSubmitMethods: [], validatorUrl: null })
</script>
`
writeFileSync(new URL('dist/index.html', import.meta.url), page)
