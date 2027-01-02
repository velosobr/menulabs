# Proposal

Chunk: `site-checkout` (`docs/breakdown/chunks/31-site-checkout.md`).
Requisitos do PRD: PED-01, PED-02, PED-04, PAG-03, NF-01 e NF-09.

## Why

O carrinho entrega um pedido pronto, mas "Continuar" não abre nada. O checkout de hoje vende sempre o primeiro produto, só para retirada e com cartão.

## What Changes

- "Continuar" abre o checkout, que vende o que está no carrinho.
- Entrega, com bairro e endereço, ou retirada.
- Nome e celular, sem conta. "Lembrar meus dados" começa desmarcado.
- Pix, dinheiro com troco e cartão, conforme a loja aceita.
- Um pedido por compra, mesmo com toques repetidos, queda de rede, recarga ou duas abas.
- Avisos do design: campos com erro, bairro que saiu da lista, sem internet, total que mudou, loja que fechou e muitas tentativas.
- Carrinho vazio só depois de a loja receber o pedido.
- O aviso de que a loja pode receber dois pedidos dá lugar à promessa do design, porque `be-orders` já garante a repetição.
- NF-01 medida no CI com o carrinho cheio.

São sete PRs empilhados: plano; checkout que vende o carrinho; entrega e pagamento; repetição e avisos; dados lembrados; situações fora do design, que esperam a aprovação do mantenedor; e arquivamento.

### Fora do escopo

| O que | Chunk |
|---|---|
| Página de acompanhamento e código Pix | `site-tracking` |
| Lojas, cardápio, entrega e pagamento do backend nas páginas | `bff-storefront`, `site-integration` |
| Aceitar Pix de verdade | `be-payments` |
| Montagem animada | `site-assembly-animated` (M3) |

## Capabilities

### New Capabilities

- `storefront-checkout`: como o cliente escolhe a entrega, se identifica, escolhe o pagamento e envia o carrinho uma vez só.

### Modified Capabilities

- `storefront-ordering`: a página vende o carrinho, e uma nova tentativa passa a prometer que não duplica.
- `storefront-pages`: sem JavaScript, o checkout leva ao cardápio; os dados do cliente só ficam no aparelho com consentimento; o limite de 3 segundos vale com o carrinho cheio.
- `storefront-cart`: continuar abre o checkout.

## Impact

- `bff/`, só nas páginas do site e nos testes delas, e `storefront/`.
- `storefront/customer.mjs`, `local-order.test.mjs` e `phone.mjs` passam a comprar pelo carrinho. `app/` não muda.
- `CONTRIBUTING.md`: a regra sobre o que o cliente digita ganha a exceção do consentimento.
- O contrato da API não muda, e não há dependência nova.
