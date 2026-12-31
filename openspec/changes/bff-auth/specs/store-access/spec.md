# Spec Delta

## ADDED Requirements

### Requirement: Conferência sempre ligada
A conferência das rotas de loja SHALL valer em todos os ambientes, sem opção para desligá-la.

#### Scenario: Ambiente local
- **WHEN** o ambiente local sobe sem configuração e alguém pede a fila de uma loja sem sessão
- **THEN** a resposta é 401, tanto no backend quanto no BFF

#### Scenario: Conta de exemplo
- **WHEN** a conta de exemplo entra no ambiente local
- **THEN** ela acessa as lojas de exemplo

## REMOVED Requirements

### Requirement: Conferência desligada só no ambiente local
**Reason**: o BFF passou a enviar o token, então nada mais precisa da conferência desligada.
**Migration**: apagar `MENULABS_STORE_ACCESS_CHECK`. O app de desenvolvimento usa o programa local que entra por ele, até `app-auth`.
