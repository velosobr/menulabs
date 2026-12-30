# Proposal

Chunk: `site-order-slice` (`docs/breakdown/chunks/23-site-order-slice.md`).
Requisito do PRD: PED-01, só a parte de enviar o pedido sem criar conta.

## Why

O BFF já aceita pedidos, mas nenhuma página envia um. Falta esta ligação para o `m0-gate` provar o caminho inteiro, do celular do cliente ao banco.

## What Changes

- Página `/{loja}/checkout`, com um produto fixo, retirada na loja, nome e celular.
- Campos de formulário e avisos do design aprovado, prontos para `site-checkout`.
- Envio pelo contrato existente, com proteção contra toque duplo e aviso claro quando a rede cai.
- Confirmação na mesma página, com o número do pedido.
- Verificação no Chrome, inclusive contra o backend real no CI.

São três PRs empilhados: a página; o envio; o arquivamento.

### Provisório

| O que | Até |
|---|---|
| Um produto só: o primeiro do cardápio, em uma unidade | `site-checkout` |
| Pagamento fixo: cartão na retirada | `site-checkout` |
| Confirmação na mesma página, sem link de acompanhamento | `site-tracking` |
| Aviso de que tentar de novo pode duplicar o pedido | `be-orders` |

### Fora do escopo

| O que | Chunk |
|---|---|
| Cardápio, montagem e carrinho | `site-menu`, `site-assembly`, `site-cart` |
| Entrega, escolha do pagamento, dados lembrados, resumo de erros, total que mudou e loja fechada | `site-checkout` |
| Página do pedido, com estado ao vivo | `site-tracking` |
| Repetir o envio sem duplicar | `be-orders` |

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

- `storefront-ordering`: o pedido passa a poder ser feito em uma página, com regras para envio duplo, queda de rede e dados do cliente.
- `storefront-pages`: diz o que acontece com o envio de pedido quando não há JavaScript.

## Impact

- `bff/` e `storefront/`. Nada muda em `backend/`, `app/` nem no contrato da API.
- O CI passa a fazer um pedido no Chrome contra o ambiente local completo.
- Nenhuma dependência nova.
