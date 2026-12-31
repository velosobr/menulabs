# Spec Delta

## ADDED Requirements

### Requirement: Lojas de exemplo abertas
No ambiente local, cada loja de exemplo SHALL aceitar pedidos de retirada a qualquer hora, no endereço que o site mostra.

#### Scenario: Pedido de madrugada
- **WHEN** alguém envia um pedido a uma loja de exemplo, em qualquer dia e hora
- **THEN** o pedido é aceito

#### Scenario: Banco de antes dos ajustes
- **WHEN** a pessoa sobe o ambiente com um banco que tem as lojas e não tem os ajustes
- **THEN** as lojas recebem os ajustes de exemplo

#### Scenario: Ajuste alterado
- **WHEN** a pessoa muda os horários ou a entrega de uma loja de exemplo e sobe o ambiente de novo
- **THEN** a mudança continua
