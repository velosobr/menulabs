# Spec Delta

## ADDED Requirements

### Requirement: Caminho do pedido verificado
O CI SHALL verificar o caminho do pedido, do site ao app, quando mudar qualquer parte dele: site, BFF, backend, app ou o que eles compartilham.

#### Scenario: Mudança só no app
- **WHEN** o pull request altera só o app
- **THEN** o CI sobe o ambiente local e verifica o caminho do pedido

#### Scenario: Pedido que não chega
- **WHEN** um pedido se perde, se repete, aparece na loja errada ou atrasa
- **THEN** o resultado final falha
