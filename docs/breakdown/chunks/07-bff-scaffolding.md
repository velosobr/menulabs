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
- Log de uma mesma requisição rastreada nas duas aplicações e respostas do BFF com o backend fora do ar.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Uma aplicação Spring separada e única para site e painel, na frente do monólito.
- O BFF não tem regra de negócio nem banco próprio: agrega, adapta e protege.

## Decisões da sessão do chunk
- Com o backend fora do ar, o cliente recebe 503 com `SERVICE_UNAVAILABLE` e o tempo para tentar de novo. O BFF continua pronto.
- Por enquanto, só a rede separa o backend. A sessão vem com `bff-auth`, e um segredo entre serviços é decidido em `deploy`.
- Não há Swagger do BFF: o contrato em `api-contract/` já tem uma página.
