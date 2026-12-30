# Fatia do pedido no BFF

| | |
|---|---|
| ID | `bff-order-slice` |
| Área | BFF |
| Tamanho | M |
| Onda | 5 |
| Depende de | `bff-scaffolding` (aplicação do BFF e cliente do backend), `be-order-slice` (pedido mínimo gravado e canal de tempo real) |
| Libera | `site-order-slice`, `app-order-slice` |
| Requisitos do PRD | NF-02 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Criação de pedido pelo site e tempo real do backend até o painel atravessando o BFF.

## Dentro do escopo
- Criação de pedido vinda do site
- Tempo real do backend até o painel
- Medição do tempo entre envio e chegada

## Fora do escopo
- Sessão real do lojista (`bff-auth`)

## Parte de
- `bff-scaffolding`: aplicação do BFF e cliente do backend.
- `be-order-slice`: pedido mínimo gravado e canal de tempo real.

## Entrega para os próximos
- Criação de pedido e tempo real para os clientes.

## Pronto quando
- Um pedido enviado ao BFF chega a um cliente de tempo real em até 5 s.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Log com os horários de envio e de chegada do pedido.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Uma aplicação Spring separada e única para site e painel, na frente do monólito.
- O BFF não tem regra de negócio nem banco próprio: agrega, adapta e protege.

## Perguntas respondidas
- **Conexão com o backend:** uma por painel ([ADR 0010](../../decisions/0010-keep-one-backend-stream-for-each-dashboard.md)).

## Para os próximos chunks
- `site-order-slice`: `POST /api/storefront/stores/{slug}/orders`, com `Idempotency-Key`. Localmente existem as lojas `brasa-27` e `massa-da-praca`. Tamanho, opção e observação são recusados.
- `app-order-slice`: fila, mudanças e `order-changes/stream`. O contrato diz como voltar depois de uma queda, também após um 503.
- `bff-auth`: conferir o acesso à loja nas rotas do painel, também durante um canal já aberto.
- `be-store-profile`: substituir `TemporaryStoresConfig`.
- `be-orders`: chave de repetição (o BFF já a envia em `Idempotency-Key`), código de acompanhamento, origem, endereço, tamanho, opções e observação.
- `be-order-lifecycle`: cancelamento e histórico de estados.
