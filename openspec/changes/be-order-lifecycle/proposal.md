# Proposal

Chunk: `be-order-lifecycle` (`docs/breakdown/chunks/57-be-order-lifecycle.md`).
Requisitos do PRD: PED-06. Mantém SEG-01, SEG-02, NF-02, NF-03 e NF-09.

## Why

O pedido chega e fica parado: nenhuma rota muda o estado dele. A loja não consegue aceitar, recusar com motivo, cancelar nem concluir, e ninguém sabe quem fez o quê. As regras já existem em `shared/`; falta aplicá-las, guardar o registro e avisar os aparelhos.

## What Changes

- A loja muda o estado do pedido, com as transições e o motivo obrigatório das regras do domínio.
- Dinheiro e cartão podem ser confirmados junto com a conclusão (`confirmPayment`).
- Cada mudança registra quem, quando, de, para e motivo, na mesma transação, e chega ao canal ao vivo.
- Pedidos novos e manuais já nascem com registro. O manual guarda quem o lançou. Os antigos ganham o que se sabe deles.
- O backend passa a responder um pedido pelo identificador, também depois de encerrado.
- A consulta pública mostra o motivo escolhido da recusa ou do cancelamento, sem o texto escrito pela loja.
- O BFF entrega ao painel o registro e o motivo, na fila e no canal.
- A fila usa um índice só dos pedidos em aberto.
- ADR 0030.

O contrato dos clientes já descreve tudo isso. Só a descrição de `OrderEvent.actor` ganha um caso: também é `null` quando a pessoa não é conhecida.

São cinco PRs empilhados: plano e ADR; registro; mudança de estado; BFF; arquivamento.

### Fora do escopo

| O que | Chunk |
|---|---|
| Confirmar o Pix, corrigir a confirmação e marcar a devolução | `be-payments` |
| Rotas de mudança de estado e de detalhe no BFF | `bff-panel-operations` |
| Consulta do acompanhamento pelo BFF | `bff-storefront` |
| Histórico e total do dia | `be-order-history` |
| Apagar o texto do motivo com os dados do cliente | `be-privacy` |
| Telas | `app-order-detail`, `app-integration`, `site-tracking` |

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

- `order-lifecycle`: mudança simultânea, repetida, confirmação junto com a conclusão, autor do registro, texto do motivo e acesso.
- `order-tracking`: motivo da recusa ou do cancelamento na consulta pública.
- `manual-orders`: registro de quem lançou.
- `order-live-updates`: mudança de estado no canal.
- `dashboard-order-feed`: registro e motivo no painel.

## Impact

- `backend/orders`, `backend/accounts` (nomes das contas), `backend/common` (interface entre os dois), `backend/app` (testes) e `bff/`, fora das páginas do site.
- Uma tabela nova, `orders.order_events`, isolada por loja, e um índice em `orders.orders`. A migração completa os pedidos existentes.
- `api-contract/openapi.yaml`: uma descrição.
- Nenhuma dependência nova.
