# Proposal

Chunk: `web-auth` (`docs/breakdown/chunks/19-web-auth.md`).
Requisito do PRD: LOJ-01 (criar conta e recuperar acesso; a criação da loja é de `web-onboarding`). Também segue NF-04 (acessibilidade) e NF-05 (textos preparados para outro idioma).

## Why

O painel web abre sem saber quem está usando, e nenhuma tela dele pode ser ligada ao BFF sem uma sessão. O lojista precisa entrar, criar a conta e recuperar o acesso pelo celular, sem ajuda, e continuar conectado durante o serviço com várias abas abertas.

## What Changes

- **Entrar e sair**, criar conta e recuperar a senha, com as 13 situações do design aprovado que valem para a web, em claro e escuro.
- **Sessão no navegador** sem token gravado: o token de acesso fica só na memória, e o refresh token fica em um cookie que o JavaScript não lê.
- **Renovação do acesso** uma por vez no navegador inteiro, mesmo com várias requisições e várias abas.
- **Páginas protegidas:** sem sessão, a pessoa vai para Entrar e depois volta para onde estava.
- **Página inicial provisória** com o botão Sair e, para a conta sem loja, uma explicação do próximo passo.
- **API simulada com sessão de verdade**, usada no desenvolvimento, nos testes e no Chrome, com as mesmas regras de renovação do backend.
- **Requisitos para o `bff-auth`** sobre o cookie, registrados no ADR 17. O contrato da API não muda.

São cinco PRs empilhados: plano; sessão; entrar e sair; criar conta e recuperar acesso; as 13 situações, o vídeo e o guia. O arquivamento vem em um sexto.

### Fora do escopo

| O que | Chunk |
|---|---|
| Criar a loja depois da conta | `web-onboarding` |
| Cookie, limite de tentativas e repasse da sessão no servidor | `bff-auth` |
| E-mail com o link e validade do link | `be-account-recovery` |
| Trocar a senha com a sessão aberta e confirmar a senha antes de uma ação sensível | `web-account-data` |
| Ligação com o BFF real | `web-config-integration` |
| Situação "No app" da página Entrar e conta do design | `app-auth` |

## Capabilities

### New Capabilities

- `web-account-access`: telas de entrar, sair, criar conta e recuperar acesso do painel web.
- `web-session`: como o painel web guarda, renova e encerra a sessão, e protege as páginas.

### Modified Capabilities

Nenhuma. A regra de não gravar tokens no navegador já está em `web-dashboard-runtime`.

## Impact

- `web/`, `CONTRIBUTING.md`, `docs/decisions/`, `docs/deliverables/` e `docs/breakdown/`.
- `app/`, `storefront/`, `bff/`, `backend/`, `design/`, `api-contract/` e o ambiente local não mudam.
- Até `bff-auth`, o painel só abre com a API simulada (`npm run dev:stub`).
- Nenhuma dependência nova.
