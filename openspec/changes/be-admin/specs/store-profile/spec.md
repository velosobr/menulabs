# store-profile

## MODIFIED Requirements

### Requirement: Consulta pública pelo link
Qualquer pessoa SHALL encontrar uma loja que não está bloqueada pelo link atual ou por um antigo, e a resposta MUST trazer só o que o site mostra a todos.

#### Scenario: Link que não existe
- **WHEN** alguém procura um link que nenhuma loja tem
- **THEN** a resposta é 404

#### Scenario: Loja bloqueada
- **WHEN** alguém procura uma loja bloqueada
- **THEN** a resposta é igual à de um link que não existe

#### Scenario: Conteúdo da resposta
- **WHEN** alguém encontra a loja pelo link
- **THEN** a resposta traz identificador e perfil, sem versão, dono nem links antigos
