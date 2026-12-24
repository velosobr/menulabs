# Base do BFF

| | |
|---|---|
| ID | `bff-scaffolding` |
| Área | BFF |
| Tamanho | M |
| Onda | 2 |
| Depende de | `repo-foundation` (monorepo, ambiente local e CI) |
| Libera | `site-foundation`, `bff-auth`, `bff-order-slice` |
| Requisitos do PRD | NF-09 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Aplicação Spring do BFF, cliente HTTP do backend, tradução de erros e rastreamento entre as duas aplicações.

## Dentro do escopo
- Projeto Spring do BFF, com áreas separadas para site e painel
- Cliente HTTP do backend, tempos limite e tradução de erros
- Rastreamento ligando BFF e backend

## Fora do escopo
- Sessão e limite de requisições (`bff-auth`)
- HTML do site (`site-foundation`)

## Parte de
- `repo-foundation`: monorepo, ambiente local e CI.

## Entrega para os próximos
- Aplicação do BFF e cliente do backend.

## Pronto quando
- O BFF sobe localmente e responde a um health check que consulta o backend simulado.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Swagger do BFF e log de uma mesma requisição rastreada nas duas aplicações.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Uma aplicação Spring separada e única para site e painel, na frente do monólito.
- O BFF não tem regra de negócio nem banco próprio: agrega, adapta e protege.

## Perguntas em aberto para a sessão do chunk
- Como o BFF prova ao backend que é ele chamando?
- O que o cliente vê quando o backend está fora do ar?
