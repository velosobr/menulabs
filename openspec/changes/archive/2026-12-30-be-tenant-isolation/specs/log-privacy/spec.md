# Spec Delta

## MODIFIED Requirements

### Requirement: Erro do banco sem valores
Um erro do banco SHALL ser registrado sem os valores gravados.

#### Scenario: Valor repetido
- **WHEN** uma gravação viola uma regra de unicidade com um nome de pessoa
- **THEN** o log mostra a regra violada e não mostra o nome

#### Scenario: Migração que falha
- **WHEN** uma migração falha por causa de uma linha com um nome de pessoa
- **THEN** o erro não mostra o nome

#### Scenario: Gravação recusada pelo isolamento
- **WHEN** o banco recusa uma linha de outra loja com um nome de pessoa
- **THEN** o log mostra a recusa e não mostra o nome
