# Spec Delta

## ADDED Requirements

### Requirement: Recuperação limitada por rede
O BFF SHALL aceitar 20 pedidos de link seguidos por rede e 20 links inválidos seguidos por rede, e depois um de cada a cada 3 minutos. Campo inválido e falha do backend MUST NOT gastar tentativa.

#### Scenario: Pedidos em massa
- **WHEN** uma rede pede links para mais de 20 e-mails seguidos, com ou sem conta
- **THEN** os seguintes recebem 429, com `Retry-After`, e outra rede continua pedindo

#### Scenario: Links inventados
- **WHEN** uma rede tenta mais de 20 links inválidos seguidos
- **THEN** os seguintes recebem 429

#### Scenario: Senha recusada
- **WHEN** a pessoa tem a senha nova recusada várias vezes
- **THEN** ela ainda consegue trocá-la
