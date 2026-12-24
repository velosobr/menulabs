# Design system do app

| | |
|---|---|
| ID | `app-design-system` |
| Área | App do painel (Compose) |
| Tamanho | M |
| Onda | 3 |
| Depende de | `app-scaffolding` (estrutura, navegação e cliente HTTP do app), `design-direction` (tokens, identidade da MenuLabs e regra de marca da loja) |
| Libera | `app-auth`, `app-availability`, `app-history`, `app-manual-order`, `app-order-detail`, `app-order-queue` |
| Requisitos do PRD | NF-04, NF-05 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Tema, componentes base e layouts adaptativos em Compose, com textos traduzíveis.

## Dentro do escopo
- Tema a partir dos tokens
- Componentes base com previews
- Layouts adaptativos para celular e desktop
- Textos preparados para tradução

## Fora do escopo
- Telas reais

## Parte de
- `app-scaffolding`: estrutura, navegação e cliente HTTP do app.
- `design-direction`: tokens, identidade da MenuLabs e regra de marca da loja.

## Entrega para os próximos
- Tema e componentes Compose.

## Pronto quando
- O catálogo de componentes abre em Android e desktop nos tamanhos previstos.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Prints do catálogo de componentes em Android e desktop, com fonte normal e ampliada.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Compose Multiplatform para Android e desktop no M1. O iOS só compila; a finalização é do M2.
- O app tem só a operação do dia. A configuração fica na web.

## Perguntas em aberto para a sessão do chunk
- Haverá tema escuro no M1?
- Quais componentes a operação realmente usa?
