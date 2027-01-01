# Spec Delta

## ADDED Requirements

### Requirement: Pedido completo no painel
A fila, a consulta e o canal SHALL trazer a origem do pedido, o endereço da entrega, o link de acompanhamento e, em cada item, tamanho, opções, unidades inclusas, valor cobrado e observação.

#### Scenario: Entrega com opções
- **WHEN** a loja recebe uma entrega com tamanho, opções e observação
- **THEN** o painel mostra tudo o que o cliente escolheu, e o endereço com o bairro

#### Scenario: Pedido manual sem telefone
- **WHEN** a fila tem um pedido manual só com o nome do cliente
- **THEN** o painel o recebe com origem `MANUAL` e sem telefone

#### Scenario: Link de acompanhamento
- **WHEN** o painel recebe um pedido
- **THEN** o link traz o código de acompanhamento, e não o identificador do pedido
