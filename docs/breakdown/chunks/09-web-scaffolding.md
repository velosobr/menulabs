# Base do painel web

| | |
|---|---|
| ID | `web-scaffolding` |
| Área | Painel web (React) |
| Tamanho | M |
| Onda | 2 |
| Depende de | `repo-foundation` (monorepo, ambiente local e CI) |
| Libera | `web-design-system` |
| Requisitos do PRD | nenhum direto |

## Unidades do inventário
- Nenhuma.

## Objetivo
SPA React com TypeScript, rotas, camada de dados, simulação da API e testes.

## Dentro do escopo
- SPA com Vite, TypeScript, rotas e camada de dados
- Tema do Tailwind a partir dos tokens
- API simulada para desenvolvimento e testes
- Testes no CI, inclusive do build publicado em um navegador

## Fora do escopo
- Componentes, formulários e textos traduzíveis (`web-design-system`)

## Parte de
- `repo-foundation`: monorepo, ambiente local e CI.

## Entrega para os próximos
- Estrutura, rotas, camada de dados e API simulada da web.

## Pronto quando
- A SPA vazia abre, e um teste com API simulada passa no CI.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Print da SPA no ar e log dos testes com API simulada.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- React com as 16 telas do painel, responsivo, porque também atende quem usa iPhone.
- Login por e-mail e senha.

## Decisões da sessão do chunk
- O painel é publicado como arquivos estáticos, com `/api` na mesma origem. Quem serve é decidido em `deploy`.
- Tipos e validação são gerados do contrato a cada build e não são versionados.
