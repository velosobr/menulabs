# Proposal

Chunk: `web-design-system` (`docs/breakdown/chunks/13-web-design-system.md`).
Requisitos do PRD: NF-04 (acessibilidade) e NF-05 (textos preparados para outro idioma).

## Why

Doze chunks de tela do painel web esperam componentes comuns, e muitos vão andar em paralelo. Sem eles, cada tela decide a própria cor, altura e forma de mostrar um erro, e nada impede contraste baixo, campo sem nome ou página mais larga que o celular.

## What Changes

- **Componentes base e formulários**, tirados das telas aprovadas do painel.
- **Navegação e layouts:** quatro abas, embaixo no celular e ao lado no computador; um ou dois painéis conforme a largura.
- **Tema escuro:** o painel passa a seguir o sistema. As cores já existem e ainda não estão ligadas.
- **Catálogo de componentes:** abre com `npm run catalog` e fica fora do painel publicado.
- **Textos:** uma pasta por idioma. O CI falha com um texto escrito no código ou uma tradução incompleta.
- **Verificação automática no Chrome**, em cada seção do catálogo: contraste, nome, foco, área de toque, fonte ampliada e largura da página.
- As telas que já existem passam a usar os componentes, sem funções novas.

São sete PRs empilhados: plano; textos e tema; catálogo e botões; campos; escolhas e conteúdo; avisos e diálogos; navegação e layouts. O arquivamento vem em um oitavo.

### Fora do escopo

| O que | Chunk |
|---|---|
| Telas reais e abas com destino | `web-auth`, `web-order-queue`, `web-menu-list`, `web-history`, `web-store-identity` e os demais chunks de tela |
| Partes de uma tela só, como total do dia, registro do pedido e aviso de pedido novo | O chunk da tela |
| Tabela | Nenhum. As telas aprovadas usam listas de linhas, também no computador |
| Tradução para inglês ou espanhol | Sem chunk; o painel fica pronto para recebê-la |

## Capabilities

### New Capabilities

- `dashboard-web-design-system`: componentes, navegação, textos e catálogo do painel web, com os limites de acessibilidade que todos seguem.

### Modified Capabilities

- `web-dashboard-runtime`: o painel publicado não leva o catálogo nem os exemplos dele.

## Impact

- `web/`, `CONTRIBUTING.md`, `LICENSING.md`, `docs/decisions/` e `docs/breakdown/`.
- `app/`, `storefront/`, `bff/`, `backend/` e `design/` não mudam.
- Nenhuma dependência nova no navegador.
