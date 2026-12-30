# Spec Delta

## ADDED Requirements

### Requirement: Chave de assinatura obrigatória
O backend SHALL falhar na subida quando a chave que assina os tokens de acesso estiver ausente ou for curta. A chave MUST NOT estar no repositório, e o ambiente local SHALL criar uma a cada subida.

#### Scenario: Sem chave
- **WHEN** o backend sobe sem a chave e fora do ambiente local
- **THEN** a subida falha com uma mensagem que aponta a configuração, sem mostrar o valor

#### Scenario: Troca da chave
- **WHEN** o backend volta com outra chave
- **THEN** os tokens de acesso antigos recebem 401, e a renovação continua funcionando
