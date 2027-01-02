# Spec Delta

## ADDED Requirements

### Requirement: Registro e motivo no painel
A fila, a consulta e o canal do BFF SHALL trazer o registro do pedido, do mais antigo ao mais novo, e, quando recusado ou cancelado, o motivo e o texto.

#### Scenario: Pedido aceito
- **WHEN** o painel recebe um pedido aceito por alguém da loja
- **THEN** ele traz o recebimento, sem nome, e o aceite, com o nome da pessoa

#### Scenario: Pedido cancelado com texto
- **WHEN** um pedido é cancelado com um motivo escrito
- **THEN** o painel recebe o motivo e o texto

#### Scenario: Envio repetido de um pedido recusado
- **WHEN** o cliente repete o envio de um pedido que a loja já recusou
- **THEN** a resposta traz o motivo, sem o texto
