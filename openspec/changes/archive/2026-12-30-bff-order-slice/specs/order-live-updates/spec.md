# Spec Delta

## ADDED Requirements

### Requirement: Próximos passos junto do pedido
O backend SHALL informar, em cada pedido, os próximos estados possíveis do pedido e do pagamento, e se há reembolso a fazer, pelas regras do domínio.

#### Scenario: Pedido novo
- **WHEN** um pedido novo aparece na fila ou no canal
- **THEN** ele pode ser aceito ou recusado, o pagamento pode ser confirmado, e não há reembolso a fazer
