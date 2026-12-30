# Spec Delta

## ADDED Requirements

### Requirement: Conexão que fica aberta
Abrir um canal com o backend SHALL terminar em até 5 segundos, com sucesso ou erro. Depois de aberto, o canal não tem duração máxima, mas MUST ser abandonado após 10 segundos sem receber nada.

#### Scenario: Backend que não responde à abertura
- **WHEN** o backend aceita a conexão e não responde
- **THEN** o cliente recebe 503

#### Scenario: Canal longo
- **WHEN** o canal passa do tempo limite das chamadas comuns, com sinais de vida
- **THEN** ele continua aberto
