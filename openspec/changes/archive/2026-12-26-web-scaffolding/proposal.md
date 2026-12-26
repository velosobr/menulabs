# Proposal

Chunk: `web-scaffolding` (`docs/breakdown/chunks/09-web-scaffolding.md`).

## Why

As telas do painel web são feitas sobre o contrato, antes do backend. Elas precisam de uma base que gere os tipos, simule a API, trate falhas do mesmo jeito e recuse no CI o que quebraria em produção.

## What Changes

- `web/`: SPA em React e TypeScript, com rotas, casca, tela de falha e de endereço inexistente.
- Tema do Tailwind a partir de `design/tokens.css`, sem a paleta padrão.
- Tipos e validação gerados de `api-contract/openapi.yaml` a cada build.
- API simulada com os exemplos do contrato, só em desenvolvimento e teste.
- Tela provisória "Suas lojas", que prova o caminho completo.
- CI confere o build publicado em um navegador: política de segurança, acessibilidade, largura e tamanho.
- CodeQL passa a analisar JavaScript e TypeScript em todo o repositório.

As decisões foram tomadas por um agente, a pedido do mantenedor.

### Fora do escopo

| O que | Chunk |
|---|---|
| Componentes, formulários, ícones e textos traduzíveis | `web-design-system` |
| Sessão, guarda de rota e erros por campo | `web-auth` |
| Quem serve os arquivos em produção | `deploy` |

## Capabilities

### New Capabilities

- `web-dashboard-runtime`: base do painel web, do contrato ao build publicado.

### Modified Capabilities

Nenhuma.

## Impact

- `web/`, `.github/`, `.gitignore`, `CONTRIBUTING.md` e os chunks 09 e 13.
- O tema passa de `web-design-system` para este chunk.
