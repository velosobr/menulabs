# order-pricing Specification

## Purpose

Define como itens, entrega e pagamento formam o total do pedido e o que o pedido guarda do momento da compra.

## Requirements

### Requirement: Total calculado pelo servidor
O servidor SHALL calcular o total com os próprios preços, em inteiros na menor unidade da moeda: soma dos itens mais a taxa de entrega.

#### Scenario: Pedido com entrega
- **WHEN** um pedido tem 2 unidades de R$ 22,00 e taxa de R$ 5,00
- **THEN** o total é R$ 49,00

#### Scenario: Retirada
- **WHEN** o cliente escolhe retirada
- **THEN** não há taxa de entrega

### Requirement: Total diferente do que o cliente viu
O servidor SHALL recusar o pedido quando o total calculado for diferente do total que o cliente viu, para mais ou para menos, e devolver o novo total.

#### Scenario: Preço mudou
- **WHEN** o preço muda entre a montagem do carrinho e o envio
- **THEN** o pedido é recusado com `TOTAL_CHANGED` e nada é gravado

### Requirement: Pedido mínimo
O pedido mínimo SHALL ser comparado com o subtotal dos itens, sem a taxa, e valer somente para entrega.

#### Scenario: Igual ao mínimo
- **WHEN** o subtotal de uma entrega é igual ao mínimo
- **THEN** o pedido é aceito

#### Scenario: Abaixo do mínimo
- **WHEN** o subtotal de uma entrega é menor que o mínimo
- **THEN** o pedido é recusado com `BELOW_MINIMUM_ORDER`

#### Scenario: Retirada abaixo do mínimo
- **WHEN** o subtotal de uma retirada é menor que o mínimo
- **THEN** o pedido é aceito

### Requirement: Taxa de entrega
A taxa SHALL ser um valor fixo ou o valor do bairro escolhido em uma lista da loja.

#### Scenario: Bairro não atendido
- **GIVEN** uma loja com taxa por bairro
- **WHEN** o bairro do pedido não está na lista
- **THEN** o pedido é recusado com `NEIGHBORHOOD_NOT_SERVED`

### Requirement: Troco
O valor para troco SHALL ser opcional, aceito somente em dinheiro e nunca menor que o total.

#### Scenario: Troco pedido
- **WHEN** o cliente paga R$ 49,00 em dinheiro e pede troco para R$ 100,00
- **THEN** o troco é R$ 51,00

#### Scenario: Valor menor que o total
- **WHEN** o valor para troco é menor que o total
- **THEN** o pedido é recusado com `CHANGE_BELOW_TOTAL`

### Requirement: Limites do pedido
O pedido SHALL ter de 1 a 50 linhas, com 1 a 50 unidades por linha, e subtotal maior que zero.

#### Scenario: Pedido vazio
- **WHEN** o pedido não tem itens
- **THEN** ele é recusado com `EMPTY_ORDER`

#### Scenario: Quantidade inválida
- **WHEN** uma linha tem 0 ou 51 unidades
- **THEN** o pedido é recusado com `INVALID_QUANTITY`

### Requirement: Todos os erros de uma vez
O sistema SHALL devolver juntos todos os erros que puder avaliar, cada um com código, local e parâmetros, sem texto pronto para o usuário.

#### Scenario: Dois itens com problema
- **WHEN** dois itens do mesmo pedido têm opções esgotadas
- **THEN** a resposta aponta os dois

### Requirement: Cópia do momento da compra
O pedido SHALL guardar nomes do produto, do tamanho, dos grupos, das opções e do bairro, preços, quantidades, unidades inclusas, valor cobrado por grupo, observação, taxa, total e moeda do momento da compra.

#### Scenario: Cardápio muda depois
- **WHEN** a loja altera nome ou preço de um produto já vendido
- **THEN** o pedido antigo continua mostrando os valores da compra

#### Scenario: Opções com inclusas
- **WHEN** um item tem 4 unidades em um grupo com 3 inclusas
- **THEN** o pedido mostra as opções com o preço de cada uma, as 3 unidades inclusas e o valor cobrado pelo grupo

#### Scenario: Produto apagado
- **WHEN** a loja apaga o produto, uma opção ou o bairro de um pedido
- **THEN** o pedido continua igual
