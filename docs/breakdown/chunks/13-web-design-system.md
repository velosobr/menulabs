# Design system da web

| | |
|---|---|
| ID | `web-design-system` |
| Área | Painel web (React) |
| Tamanho | M |
| Onda | 3 |
| Depende de | `web-scaffolding` (estrutura, rotas, camada de dados e API simulada da web), `design-direction` (tokens, identidade da MenuLabs e regra de marca da loja) |
| Libera | `web-auth`, `web-account-data`, `web-history`, `web-manual-order`, `web-menu-list`, `web-option-groups`, `web-order-detail`, `web-order-queue`, `web-payment-settings`, `web-product-editor`, `web-store-identity`, `web-store-settings` |
| Requisitos do PRD | NF-04, NF-05 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Tema, componentes base, formulários e layout responsivo que funcione no celular.

## Dentro do escopo
- Tema a partir dos tokens
- Componentes base, formulários e tabelas
- Layout responsivo que funcione no celular
- Textos preparados para tradução

## Fora do escopo
- Telas reais

## Parte de
- `web-scaffolding`: estrutura, rotas, camada de dados e API simulada da web.
- `design-direction`: tokens, identidade da MenuLabs e regra de marca da loja.

## Entrega para os próximos
- Tema e componentes React responsivos.

## Pronto quando
- O catálogo de componentes passa na verificação de acessibilidade.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Prints do catálogo em celular e computador e relatório de acessibilidade.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- React com as 16 telas do painel, responsivo, porque também atende quem usa iPhone.
- Login por e-mail e senha.

## Perguntas em aberto para a sessão do chunk
- Como a navegação das 16 telas se comporta no celular?
- Haverá tema escuro no M1?
