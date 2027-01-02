# Spec Delta

## MODIFIED Requirements

### Requirement: Pedido só com a loja configurada
Uma loja sem entrega e sem retirada SHALL recusar todo pedido, mesmo com cardápio. Uma loja que não escolheu nenhum meio de pagamento SHALL recusar todo pedido, em qualquer ambiente. O pedido SHALL aceitar só os meios que a loja tem quando ele chega ao servidor, e Pix MUST NOT ser aceito sem a chave da loja.

#### Scenario: Loja com cardápio e sem configuração
- **WHEN** um cliente envia um pedido para uma loja recém-criada
- **THEN** ele é recusado com `FULFILLMENT_NOT_AVAILABLE`

#### Scenario: Loja sem meio de pagamento
- **WHEN** a loja tem retirada e cardápio, mas não escolheu os meios de pagamento
- **THEN** o pedido é recusado com `PAYMENT_METHOD_NOT_AVAILABLE`

#### Scenario: Pix sem chave
- **WHEN** um cliente escolhe Pix em uma loja que só aceita dinheiro e cartão
- **THEN** o pedido é recusado com `PAYMENT_METHOD_NOT_AVAILABLE`

#### Scenario: Pix com chave
- **WHEN** um cliente escolhe Pix em uma loja que aceita Pix
- **THEN** o pedido é aceito, com o pagamento `PENDING`
