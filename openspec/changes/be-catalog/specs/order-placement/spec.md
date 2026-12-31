# Spec Delta

## ADDED Requirements

### Requirement: Preço do cardápio da loja
O pedido SHALL usar nome, preço e disponibilidade do cardápio atual da loja que o recebe. Um produto de outra loja MUST ser tratado como inexistente.

#### Scenario: Preço que mudou
- **GIVEN** um cliente que viu o produto por um preço
- **WHEN** a loja muda o preço, e o cliente envia o pedido com o total antigo
- **THEN** o pedido é recusado com `TOTAL_CHANGED`, com os dois valores

#### Scenario: Item que esgotou
- **WHEN** o cliente pede um produto que a loja marcou como esgotado
- **THEN** o pedido é recusado com `PRODUCT_UNAVAILABLE`, e nada é gravado

#### Scenario: Produto de outra loja
- **WHEN** o pedido traz um produto que só outra loja vende
- **THEN** o pedido é recusado com `PRODUCT_UNAVAILABLE`

### Requirement: Pedido só com a loja configurada
Fora do ambiente local, uma loja sem forma de entrega e de pagamento SHALL recusar todo pedido, mesmo com cardápio.

#### Scenario: Loja com cardápio e sem configuração
- **WHEN** um cliente envia um pedido fora do ambiente local
- **THEN** ele é recusado com `FULFILLMENT_NOT_AVAILABLE`
