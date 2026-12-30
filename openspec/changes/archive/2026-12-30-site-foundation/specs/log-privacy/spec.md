# Spec Delta

## MODIFIED Requirements

### Requirement: Mesma proteção no BFF
O BFF SHALL seguir os requisitos de máscara, requisição não registrada, verificação de vazamento e saída pelo log que valem para o backend.

#### Scenario: Erro do backend que repete a requisição
- **WHEN** o backend responde um erro com dados pessoais no corpo
- **THEN** nada disso aparece em logs, métricas ou rastreamento do BFF

#### Scenario: Pedido e canal de tempo real
- **WHEN** um pedido com nome e telefone é criado, listado e entregue pelo canal, ou chega ilegível do backend
- **THEN** nenhum dos dois aparece em logs, métricas ou rastreamento do BFF

#### Scenario: Página do site
- **WHEN** uma página do site é aberta com dados pessoais no endereço, ou falha por causa de um erro do backend que os repete
- **THEN** nada disso aparece em logs, métricas ou rastreamento do BFF
