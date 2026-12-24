# Base do app do painel

| | |
|---|---|
| ID | `app-scaffolding` |
| Área | App do painel (Compose) |
| Tamanho | M |
| Onda | 2 |
| Depende de | `repo-foundation` (monorepo, ambiente local e CI) |
| Libera | `app-design-system`, `app-order-slice` |
| Requisitos do PRD | nenhum direto |

## Unidades do inventário
- Nenhuma.

## Objetivo
Módulos KMP, injeção, navegação e cliente HTTP para Android e desktop, com iOS compilando.

## Dentro do escopo
- Módulos KMP e plugins de build
- Injeção, navegação e cliente HTTP
- Android e desktop rodando, iOS compilando no CI

## Fora do escopo
- Tema e componentes (`app-design-system`)
- Finalização do desktop (`app-desktop`)

## Parte de
- `repo-foundation`: monorepo, ambiente local e CI.

## Entrega para os próximos
- Estrutura, navegação e cliente HTTP do app.

## Pronto quando
- O app vazio abre em Android e desktop, e o alvo iOS compila no CI.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Prints do app vazio em Android e desktop e log do iOS compilando no CI.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Compose Multiplatform para Android e desktop no M1. O iOS só compila; a finalização é do M2.
- O app tem só a operação do dia. A configuração fica na web.

## Perguntas em aberto para a sessão do chunk
- Quais versões mínimas de Android e de sistemas de desktop?
- O CI com macOS para compilar iOS cabe no limite gratuito?
