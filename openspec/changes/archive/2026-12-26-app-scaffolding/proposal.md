# Proposal

Chunk: `app-scaffolding` (`docs/breakdown/chunks/08-app-scaffolding.md`).

## Why

As telas do app são feitas sobre o contrato, antes do backend. Elas precisam de uma base que rode em Android e desktop, trate falhas como o painel web e nunca envie um pedido duas vezes. Quem só mexe no backend não pode precisar do SDK do Android.

## What Changes

- `app/`: um módulo multiplataforma com o painel e uma casca para Android. O desktop roda e o iOS compila.
- Navegação, injeção, cliente HTTP, textos de falha e a tela "Suas lojas", que prova o caminho completo.
- Os tokens de `design/` passam a gerar também `DesignTokens.kt`.
- `npm run stub`, em `api-contract/`: servidor local com os exemplos do contrato.
- O app só entra no build quando há SDK do Android (ADR 7).
- Job `app` no CI, com o APK de teste como artefato.

As decisões foram tomadas por um agente, a pedido do mantenedor.

### Fora do escopo

| O que | Chunk |
|---|---|
| Componentes, layouts adaptativos e tema escuro | `app-design-system` |
| Login e armazenamento de sessão | `app-auth` |
| Instaladores e assinatura do desktop | `app-desktop` |
| Endereço de produção e assinatura do Android | `deploy` |

## Capabilities

### New Capabilities

- `dashboard-app-runtime`: base do app do painel, do contrato ao aplicativo.

### Modified Capabilities

Nenhuma.

## Impact

- `app/`, `api-contract/`, `design/`, `build-logic/`, `.github/`, arquivos do Gradle na raiz e os chunks 08 e 12.
- O tema passa de `app-design-system` para este chunk.
- Duas entregas: a preparação, sem o app, e o app.
