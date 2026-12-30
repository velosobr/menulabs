## Why

A primeira direção visual foi escolhida sem o usuário ver as opções. Ele pediu para refazer o chunk `design-direction` com a skill `design` e aprovou a direção "Quitanda", com letras próprias e tema escuro no painel. Os tokens do código ainda trazem as cores antigas.

## What Changes

- Cores, letras, formas e símbolo da MenuLabs passam a ser os do design aprovado (`docs/design/`).
- As cores ganham um conjunto escuro, usado só por quem segue o tema do sistema: painel web e app.
- As interfaces passam a usar as fontes Gabarito e Figtree, guardadas no repositório. Continua proibido chamar terceiros.
- Requisitos do PRD: LOJ-02, NF-04. Chunk: `design-direction`.

## Fora do escopo

- Componentes e escolha do tema em cada código: `site-foundation`, `web-design-system` e `app-design-system`.
- Fontes no app, que precisam de outro formato: `app-design-system`.
- Destaque e foto de capa no contrato: mudança `featured-product-and-cover`.

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

- `design-tokens`: tema escuro e fontes próprias.

## Impact

- `design/`: tokens, arquivos gerados, fontes e símbolo.
- `web/src/index.css`: novos nomes no tema e fontes.
- App: muda de cor sem mudar de código e ganha o símbolo novo, também no ícone do Android.
