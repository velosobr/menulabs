# Proposal

Chunk: `app-design-system` (`docs/breakdown/chunks/12-app-design-system.md`).
Requisitos do PRD: NF-04 (acessibilidade) e NF-05 (textos preparados para outro idioma).

## Why

Seis chunks de tela do app esperam componentes comuns. Hoje cada tela desenha os seus, sem as letras da marca, e nada impede um texto cortado, um contraste baixo ou um botão pequeno demais.

## What Changes

- **Letras e cores:** Gabarito e Figtree no app, e as cores que faltavam para igualar o design: aviso de erro, botão de perigo, aviso rápido, diálogo.
- **Componentes base:** os que a operação usa, tirados das telas aprovadas do app.
- **Layouts:** menu embaixo no celular e ao lado no computador; um ou dois painéis conforme a largura.
- **Catálogo de componentes:** abre em Android e desktop, só no app de desenvolvimento.
- **Textos:** todos em um arquivo por idioma. O build falha com um texto escrito no código ou uma tradução incompleta.
- **Verificação automática** de contraste, área de toque e corte com fonte ampliada, em cada componente do catálogo.
- As telas que já existem passam a usar os componentes, sem funções novas.

São seis PRs empilhados: cores e letras; catálogo e botões; campos e escolhas; avisos e diálogos; layouts e textos; arquivamento.

### Fora do escopo

| O que | Chunk |
|---|---|
| Telas reais, abas com destino, som e filtros da fila | `app-order-queue`, `app-order-detail`, `app-manual-order`, `app-history`, `app-availability` |
| Tela de entrar e sessão | `app-auth` |
| Partes de uma tela só, como total do dia e registro do pedido | O chunk da tela |
| Tradução para inglês ou espanhol | Sem chunk; o app fica pronto para recebê-la |
| Cores no painel web | `web-design-system` |

## Capabilities

### New Capabilities

- `dashboard-app-design-system`: componentes, layouts, textos e catálogo do app, com os limites de acessibilidade que todos seguem.

### Modified Capabilities

- `design-tokens`: o limite de peso das fontes vale para o que o navegador baixa; o app leva as mesmas letras em outro formato.
- `dashboard-app-runtime`: o app publicado não leva o catálogo.

## Impact

- `app/`, `design/`, `settings.gradle.kts`, `CONTRIBUTING.md` e `docs/breakdown/`.
- `design/` ganha cores. Uma muda de valor, o fundo do aviso de erro no escuro, e isso chega ao painel web. O site é só claro e não muda.
- Nenhuma dependência nova no app. `web/`, `storefront/`, `bff/` e `backend/` não mudam.
