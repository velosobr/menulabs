# Spec Delta

## MODIFIED Requirements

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
