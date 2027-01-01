# Spec Delta

## MODIFIED Requirements

### Requirement: Consulta pública pelo link
Qualquer pessoa SHALL encontrar uma loja pelo link atual ou por um antigo, e a resposta MUST trazer só o que o site mostra a todos: identificador, perfil, abertura, horários, entrega e retirada. O endereço SHALL aparecer somente com a retirada ligada.

#### Scenario: Link que não existe
- **WHEN** alguém procura um link que nenhuma loja tem
- **THEN** a resposta é 404

#### Scenario: Conteúdo da resposta
- **WHEN** alguém encontra a loja pelo link
- **THEN** a resposta não traz versões, dono nem links antigos

#### Scenario: Loja que só entrega
- **GIVEN** uma loja com endereço salvo e retirada desligada
- **WHEN** alguém a encontra pelo link
- **THEN** a resposta não traz o endereço
