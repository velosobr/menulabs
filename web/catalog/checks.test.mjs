import assert from 'node:assert/strict'
import { after, before, describe, test } from 'node:test'
import { chromium } from 'playwright-core'
import { accessibility, keyboard, overflow, touchArea } from './checks.mjs'

let browser
let browserContext
before(async () => {
  browser = await chromium.launch({ channel: 'chrome' })
  browserContext = await browser.newContext({ viewport: { width: 390, height: 800 } })
})
after(() => browser?.close())

const styles = `
  body { margin: 0; background: #fff; color: #172019; font: 16px/24px system-ui; }
  button, input { min-width: 48px; min-height: 48px; }
  :focus-visible { outline: 3px solid #07602f; outline-offset: 2px; }
  main { padding: 16px; }`

const good = '<label for="a">Nome</label> <input id="a" /> <button>Salvar</button> <input type="time" aria-label="Abre" /> <button>Voltar</button>'

const mistakes = [
  [accessibility, 'low contrast', '<p style="color: #b0b0b0">Pago</p>', /color-contrast.*Pago/],
  [accessibility, 'contrast that cannot be measured', '<p style="background: linear-gradient(#fff, #000)">Pago</p>', /color-contrast.*Pago/],
  [accessibility, 'field without a name', '<input />', /label: /],
  [accessibility, 'button without a name', '<button><svg></svg></button>', /button-name/],
  [touchArea, 'small button', '<button style="min-width: 0; min-height: 0; width: 30px; height: 30px">+</button>', /has 30 x 30 px/],
  [overflow, 'page wider than the phone', '<div style="width: 420px">Pedidos</div>', /in a screen of 390/],
  [overflow, 'long word that leaves the screen', `<p>${'Residencial'.repeat(8)}</p>`, /in a screen of 390/],
  [overflow, 'text cut by its box', '<p style="height: 24px; overflow: hidden; width: 80px">Residencial das Palmeiras</p>', /is cut/],
  [overflow, 'text that leaves its box', '<p style="height: 24px; background: #eee; width: 80px">Residencial das Palmeiras</p>', /leaves its box/],
  [
    overflow,
    'text over its neighbor',
    '<div style="display: flex; width: 120px"><span style="flex: 1; min-width: 0">Acompanhamentos</span><span style="flex: 1; min-width: 0">Loja</span></div>',
    /leaves its box/,
  ],
  [keyboard, 'focus that does not show', '<button style="outline: none">Salvar</button>', /Salvar.*has no visible focus/],
  [keyboard, 'focus with low contrast', '<button style="outline-color: #ddd">Salvar</button>', /contrast of 1/],
  [keyboard, 'focus that is cut', '<div style="overflow: hidden"><button>Salvar</button></div>', /focus that is cut/],
  [keyboard, 'covered focus', '<button>Salvar</button><div style="position: fixed; inset: 0; background: #fff">Aviso</div>', /is covered/],
  [
    keyboard,
    'keyboard that cannot leave',
    '<button>Um</button><button onkeydown="if (event.key === \'Tab\') event.preventDefault()">Dois</button><button>Tres</button>',
    /Tab stops at .*Dois.* does not reach .*Tres/,
  ],
  [
    keyboard,
    'keyboard that goes back',
    '<button id="um">Um</button><button onkeydown="if (event.key === \'Tab\') { event.preventDefault(); um.focus() }">Dois</button><button>Tres</button>',
    /does not reach .*Tres/,
  ],
  [keyboard, 'control out of the keyboard', '<button>Um</button><button tabindex="-1">Dois</button>', /does not reach .*Dois/],
]

async function open(context, content) {
  const page = await browserContext.newPage()
  context.after(() => page.close())
  await page.setContent(`<!doctype html><html lang="pt-BR"><head><title>Teste</title><style>${styles}</style></head><body><main><h1>Teste</h1>${content}</main></body></html>`)
  return page
}

describe('checks', { concurrency: 6 }, () => {
  for (const [check, name, content, message] of mistakes) {
    test(`${check.name} finds: ${name}`, async (context) => {
      const problems = await check(await open(context, content))
      assert.match(problems.join('\n'), message)
    })
  }

  for (const check of [accessibility, touchArea, overflow, keyboard]) {
    test(`${check.name} accepts a correct page`, async (context) => {
      assert.deepEqual(await check(await open(context, good)), [])
    })
  }

  for (const [place, content] of [
    ['page', good],
    ['dialog', `<dialog id="d">${good}</dialog><script>d.showModal()</script>`],
  ]) {
    test(`keyboard starts at the first control of the ${place} and never leaves it`, async (context) => {
      const page = await open(context, content)
      await page.evaluate(() => {
        window.path = []
        addEventListener('blur', ({ target }) => target === window && window.path.push('left the page'))
        addEventListener('focusin', ({ target }) => target.matches('input, button') && window.path.push(target.id || target.ariaLabel || target.textContent))
      })
      for (const walk of [1, 2, 3, 4]) {
        assert.deepEqual(await keyboard(page), [], `walk ${walk}`)
        assert.deepEqual(await page.evaluate('window.path.splice(0)'), ['a', 'Salvar', 'Abre', 'Voltar'], `walk ${walk}`)
      }
      assert.equal(await page.evaluate("document.querySelectorAll('span').length"), 0)
    })
  }
})
