# Spec Delta

## ADDED Requirements

### Requirement: Pedido conforme os ajustes da loja
O pedido SHALL usar horários, pausa, entrega, retirada e pedido mínimo que a loja tem quando ele chega ao servidor. Um pedido já aceito MUST NOT mudar quando a loja muda.

#### Scenario: Loja fechada
- **WHEN** o pedido chega fora do horário
- **THEN** ele é recusado com `STORE_CLOSED` e a próxima abertura, junto com os outros problemas, e nada é gravado

#### Scenario: Loja pausada com o carrinho aberto
- **WHEN** a loja pausa, e o cliente envia o pedido
- **THEN** ele é recusado com `STORE_PAUSED`

#### Scenario: Taxa que mudou com o carrinho aberto
- **GIVEN** um cliente que viu a taxa do bairro por um valor
- **WHEN** a loja muda a taxa, e o total é calculado de novo
- **THEN** o total antigo é recusado com `TOTAL_CHANGED`, com os dois valores

#### Scenario: Bairro que saiu da lista ou é de outra loja
- **WHEN** o pedido traz um bairro que a loja apagou ou que só outra loja atende
- **THEN** ele é recusado com `NEIGHBORHOOD_NOT_SERVED`

#### Scenario: Loja inexistente
- **WHEN** o pedido é enviado para uma loja que não existe
- **THEN** a resposta é 404

### Requirement: Entrega espera o endereço no pedido
Enquanto o pedido não guardar o endereço do cliente, a rota de pedido SHALL recusar toda entrega.

#### Scenario: Pedido de entrega
- **WHEN** um cliente pede entrega em uma loja que entrega
- **THEN** o pedido é recusado com `FULFILLMENT_NOT_AVAILABLE`, e nada é gravado

## MODIFIED Requirements

### Requirement: Pedido só com a loja configurada
Uma loja sem entrega e sem retirada SHALL recusar todo pedido, mesmo com cardápio. Fora do ambiente local, toda loja SHALL recusar todo pedido até que os meios de pagamento existam. Pix MUST NOT ser aceito sem a chave da loja.

#### Scenario: Loja com cardápio e sem configuração
- **WHEN** um cliente envia um pedido para uma loja recém-criada
- **THEN** ele é recusado com `FULFILLMENT_NOT_AVAILABLE`

#### Scenario: Pix sem chave
- **WHEN** um cliente escolhe Pix no ambiente local
- **THEN** o pedido é recusado com `PAYMENT_METHOD_NOT_AVAILABLE`
