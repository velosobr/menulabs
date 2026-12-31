# Proposal

Chunk: `app-auth` (`docs/breakdown/chunks/18-app-auth.md`).
Requisito do PRD: LOJ-01 (entrar; criar a conta e recuperar o acesso ficam na web). Também protege NF-03: uma falha de rede não pode desconectar o balcão.

## Why

O app abre uma loja fixa da configuração e não envia token, então só funciona atrás de `bff/local/signed-in.mjs`. O lojista precisa entrar no Android e no computador, continuar conectado durante o serviço e sair sem deixar pedidos à vista.

## What Changes

- **Entrar** no app, com as situações do design aprovado que valem para ele, em claro e escuro.
- **Sessão guardada** na área protegida de cada sistema. Sem área protegida, ela dura só até o app fechar.
- **Renovação automática**, uma por vez, sem desconectar por queda de rede ou erro do servidor.
- **Lojas da conta:** quem tem uma abre direto nela, quem tem várias escolhe, e quem não tem é levado para a web.
- **Sair**, em "Suas lojas". A fila fecha na hora, também sem internet.
- **A loja fixa sai do build**, inclusive no app de desenvolvimento.
- **`OrderJourneyTest` entra de verdade**, e `bff/local/signed-in.mjs` é apagado, com os passos dele no CI e no `CONTRIBUTING.md`.

As partes fora do design (frase da senha, ícone da loja na fila, "Suas lojas" com Sair e conta sem loja) foram aprovadas pelo usuário em 2026-12-31.

São cinco PRs: plano; área protegida; sessão; telas; caminho real, com o vídeo. O arquivamento vem em um sexto.

### Fora do escopo

| O que | Chunk |
|---|---|
| Criar conta e trocar a senha esquecida | `web-auth` e `be-account-recovery` |
| Menu lateral, nome da loja no menu e detalhe do pedido | `app-order-queue` |
| Trazer a janela para a frente ao abrir o app de novo no computador, e assinar o instalador | `app-desktop` |
| Sessão no iOS | M2 |
| Endereço público do BFF e do painel | `deploy` |

## Capabilities

### New Capabilities

- `dashboard-app-access`: telas de entrar, escolher a loja e sair do app.
- `dashboard-app-session`: como o app guarda, renova e encerra a sessão.

### Modified Capabilities

- `dashboard-app-runtime`: a loja do build deixa de existir, e a proteção dos dados no aparelho passa a citar a sessão.
- `dashboard-app-orders`: a fila pertence a uma sessão e fecha com ela.
- `order-journey`: o app do teste entra com a conta da loja.

## Impact

- `app/`, `gradle.properties`, `.github/`, `CONTRIBUTING.md`, `docs/`, `bff/local/signed-in.mjs` (apagado) e um teste de `storefront/`, `local-order.test.mjs`, com autorização do usuário.
- O contrato da API, `bff/src`, `backend/` e `web/` não mudam.
- Dependência nova no desktop: JNA (Apache-2.0), para chamar a área protegida de cada sistema.
