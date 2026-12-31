# Spec Delta

## MODIFIED Requirements

### Requirement: Credenciais fora dos registros
Senha, token de acesso, refresh token e chave de assinatura MUST NOT aparecer em logs, métricas ou rastreamento do backend nem do BFF, inclusive quando a requisição é recusada. Backend e BFF SHALL mascarar os tokens que chegarem ao log.

#### Scenario: Uso completo da conta
- **WHEN** alguém se cadastra, entra, erra a senha, renova, reutiliza um token, confirma a senha e sai
- **THEN** nome, e-mail, senha e tokens não aparecem em logs, métricas ou rastreamento

#### Scenario: Uso completo pelo BFF
- **WHEN** o mesmo acontece pelo BFF, nos dois formatos, inclusive com o backend falhando e com o limite atingido
- **THEN** nome, e-mail, senha, tokens e cookie não aparecem em logs, métricas ou rastreamento do BFF

#### Scenario: Senha registrada por engano
- **WHEN** alguém registra o corpo de um cadastro no log
- **THEN** o build falha

#### Scenario: Token em uma mensagem de erro
- **WHEN** uma exceção registrada contém um token
- **THEN** o log mostra o token mascarado
