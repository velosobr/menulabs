# Spec Delta

## ADDED Requirements

### Requirement: Mesma proteção no BFF
O BFF SHALL seguir os requisitos de máscara, requisição não registrada, verificação de vazamento e saída pelo log que valem para o backend.

#### Scenario: Erro do backend que repete a requisição
- **WHEN** o backend responde um erro com dados pessoais no corpo
- **THEN** nada disso aparece em logs, métricas ou rastreamento do BFF
