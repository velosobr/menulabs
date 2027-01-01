# Proposal

Chunk: `be-orders` (`docs/breakdown/chunks/56-be-orders.md`).
Requisitos do PRD: PED-01, PED-02, PED-03, PED-04, PED-05 e PED-07. Mantém SEG-02, NF-03 e NF-09.

## Why

O pedido de hoje só guarda produto e quantidade, para retirada. Tamanho, opções, observação e entrega são recusados, e repetir um envio depois de uma queda cria dois pedidos. Falta também o código com que o cliente acompanha o pedido e a forma de a loja lançar o que chegou pela conversa.

## What Changes

- O pedido guarda a cópia de tamanho, opções, unidades inclusas, observação, endereço, bairro e taxa do momento da compra.
- A entrega passa a ser aceita, com endereço obrigatório.
- A chave de repetição vale: o mesmo envio devolve o mesmo pedido, também quando os dois chegam juntos. A mesma chave com outro conteúdo é recusada.
- Cada pedido ganha um código de acompanhamento aleatório, com consulta pública sem dado do cliente.
- A loja lança um pedido manual, com os itens do cardápio, mesmo fechada, pausada ou abaixo do mínimo.
- O BFF para de recusar tamanho, opções e observação, e entrega ao painel origem, endereço, itens completos e link de acompanhamento.
- ADR 0027.

O contrato dos clientes não muda: ele já descreve tudo isso.

São seis PRs empilhados: plano e ADR; pedido completo; repetição e acompanhamento; pedido manual; BFF; arquivamento.

### Fora do escopo

| O que | Chunk |
|---|---|
| Mudança de estado, motivo e registro de quem fez | `be-order-lifecycle` |
| Pix e meios de pagamento da loja | `be-payments` |
| Apagar ou anonimizar os dados do cliente | `be-privacy` |
| Consulta do acompanhamento pelo BFF | `bff-storefront` |
| Pedido manual pelo BFF | `bff-panel-operations` |
| Texto que avisa que a loja pode receber dois pedidos | `site-checkout` |
| Páginas do checkout e do acompanhamento | `site-checkout`, `site-tracking` |

## Capabilities

### New Capabilities

- `manual-orders`: pedido lançado pela loja, com o que ele ignora e quem pode lançá-lo.
- `order-tracking`: código de acompanhamento e o que a consulta pública mostra.

### Modified Capabilities

- `order-placement`: entrega com endereço, preço enviado pelo cliente ignorado e envio repetido.
- `order-pricing`: a cópia da compra inclui tamanho, opções, observação e bairro.
- `storefront-ordering`: o BFF repassa o pedido completo, e a repetição devolve o mesmo pedido.
- `dashboard-order-feed`: o painel recebe o pedido completo.

## Impact

- `backend/orders`, `backend/accounts` (rota pública), `backend/app` (testes) e `bff/`, fora das páginas do site.
- Duas migrações nas tabelas de pedido, que completam os pedidos existentes, e uma tabela nova sem isolamento, `orders.tracking_codes`.
- A rota de pedido do backend passa a exigir `Idempotency-Key`. O BFF já a envia.
- Nenhuma dependência nova.
