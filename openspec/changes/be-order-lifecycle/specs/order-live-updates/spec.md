# Spec Delta

## ADDED Requirements

### Requirement: Mudança de estado no canal
Cada mudança de estado gravada SHALL chegar em até 5 segundos a cada conexão aberta da loja, também quando encerra o pedido. Um pedido repetido que não muda nada MUST NOT avançar o cursor.

#### Scenario: Pedido aceito em outro aparelho
- **WHEN** alguém aceita um pedido com outro aparelho conectado
- **THEN** o outro recebe o pedido como `ACCEPTED`, com o registro

#### Scenario: Pedido encerrado
- **WHEN** um pedido é concluído, recusado ou cancelado
- **THEN** ele chega ao canal e sai da fila

#### Scenario: Estado repetido
- **WHEN** a loja pede o estado em que o pedido já está
- **THEN** nada chega ao canal
