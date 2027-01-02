# Spec Delta

## ADDED Requirements

### Requirement: Registro de quem lançou
O pedido manual SHALL nascer com o registro do recebimento e do aceite, os dois com a conta de quem o lançou.

#### Scenario: Pedido lançado
- **WHEN** alguém da loja lança um pedido
- **THEN** o pedido mostra `RECEIVED` e `ACCEPTED`, com o nome dessa pessoa

#### Scenario: Envio repetido por outra pessoa
- **WHEN** o mesmo lançamento chega de novo com a mesma chave
- **THEN** o registro continua com quem lançou primeiro, sem linha nova
