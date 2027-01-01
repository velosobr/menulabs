# log-privacy

## ADDED Requirements

### Requirement: Operações administrativas fora dos registros
E-mail, nome, senha, token e link MUST NOT aparecer em logs, métricas ou rastreamento quando um administrador ajuda uma pessoa ou bloqueia uma loja, inclusive quando a operação é recusada. O log SHALL mostrar o identificador da operação.

#### Scenario: Ajuda completa
- **WHEN** o administrador envia um link, pede a troca de e-mail, erra o endereço e bloqueia a loja da pessoa
- **THEN** o log mostra as operações, e nenhum dado pessoal aparece em logs, métricas ou rastreamento
