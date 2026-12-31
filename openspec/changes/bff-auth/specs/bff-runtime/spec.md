# Spec Delta

## ADDED Requirements

### Requirement: Endereço do painel obrigatório
O BFF SHALL falhar na subida quando o endereço do painel não estiver configurado fora do ambiente local, ou quando não for um endereço completo sem caminho.

#### Scenario: Sem endereço do painel
- **WHEN** o BFF sobe sem o endereço do painel e fora do ambiente local
- **THEN** a subida falha com uma mensagem que aponta a configuração
