# Spec Delta

## ADDED Requirements

### Requirement: App com a conta da loja
A verificação do caminho inteiro SHALL usar o app como o lojista usa: entrar com e-mail e senha na tela, escolher a loja e receber os pedidos, direto do BFF.

#### Scenario: Entrada no teste
- **WHEN** a verificação começa
- **THEN** o app entra com a conta de exemplo, e nenhum intermediário acrescenta a identidade

#### Scenario: Token recusado durante o serviço
- **WHEN** o servidor recusa o token de acesso com a fila aberta
- **THEN** o app renova a sessão, e os pedidos seguintes aparecem

#### Scenario: Depois de sair
- **WHEN** a pessoa sai
- **THEN** o BFF recusa os tokens daquela sessão
