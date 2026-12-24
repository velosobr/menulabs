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

## Perguntas em aberto para a sessão do chunk
- Uma conexão do BFF com o backend por painel ou compartilhada?
