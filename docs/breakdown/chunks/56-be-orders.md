# Criação do pedido

| | |
|---|---|
| ID | `be-orders` |
| Área | Backend |
| Tamanho | M |
| Onda | 10 |
| Depende de | `be-catalog` (cardápio e consulta de preços para o pedido), `be-store-settings` (loja aberta ou fechada e taxa de entrega) |
| Libera | `be-order-lifecycle`, `be-payments` |
| Requisitos do PRD | PED-01, PED-02, PED-03, PED-04, PED-05, PED-07 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Total calculado no servidor, cópia de nomes e preços, proteção contra duplicidade, link de acompanhamento e pedido manual.

## Dentro do escopo
- Total calculado no servidor
- Cópia de nomes e preços
- Proteção contra pedido repetido
- Link de acompanhamento difícil de adivinhar
- Pedido manual do lojista

## Fora do escopo
- Mudança de estado (`be-order-lifecycle`)
- Pix (`be-payments`)

## Parte de
- `be-catalog`: cardápio e consulta de preços para o pedido.
- `be-store-settings`: loja aberta ou fechada e taxa de entrega.

## Entrega para os próximos
- Pedido completo e link de acompanhamento.

## Pronto quando
- Preço adulterado é ignorado e o reenvio do mesmo pedido não o duplica.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Swagger com preço adulterado ignorado e envio repetido devolvendo o mesmo pedido.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Monólito modular em Spring Boot com Kotlin e Postgres, sem microsserviços.
- Módulos não dependem uns dos outros. A consulta de preços usa uma interface em `:common`.
- Todo dado de negócio é isolado por loja, com Row Level Security.

## Perguntas em aberto para a sessão do chunk
- O que responder quando o preço mudou com o carrinho aberto?
- Pedido manual aceita item fora do cardápio?

## Para esta sessão, de `be-catalog`
- `StoreMenus.findProducts` já traz tamanhos, grupos e esgotados. Falta o pedido receber tamanho, opções e observação, e guardar a cópia deles.
- O identificador do produto no pedido é só uma referência: o produto pode ter sido apagado.

## Para esta sessão, de `be-store-settings`
- `StoreOrderRules.findOrderRules`, em `:common`, já traz moeda, entrega com taxa por bairro, retirada, mínimo, pagamento e abertura. O pedido só precisa receber `neighborhoodId` e o endereço do cliente.
- Apagar `withoutDelivery`, em `OrderPlacement`: até o endereço ser guardado, a rota recusa toda entrega.
- Copiar o nome do bairro e a taxa. O bairro pode ser apagado depois.
- O pedido manual ignora `availability`, e o mínimo só avisa.
- `STORE_CLOSED` traz `nextOpening` em segundos, porque `params` só aceita números.
