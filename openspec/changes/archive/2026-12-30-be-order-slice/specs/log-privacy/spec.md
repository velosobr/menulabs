# Spec Delta

## MODIFIED Requirements

### Requirement: Verificação automática de vazamento
Um teste SHALL enviar valores pessoais falsos por todas as entradas de uma requisição e falhar se algum aparecer em logs, métricas ou rastreamento.

#### Scenario: Registro de requisições ligado por engano
- **WHEN** alguém liga o registro do conteúdo das requisições
- **THEN** o build falha

#### Scenario: Pedido e canal de tempo real
- **WHEN** um pedido com nome e telefone é criado, listado e entregue pelo canal
- **THEN** nenhum dos dois aparece em logs, métricas ou rastreamento
