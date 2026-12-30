# Spec Delta

## MODIFIED Requirements

### Requirement: Formato único de erro
Toda resposta de erro SHALL seguir o formato de problema da RFC 9457, com um `code` estável.

#### Scenario: Rota inexistente
- **WHEN** o cliente, com sessão, chama uma rota que não existe
- **THEN** a resposta é 404 no formato de problema, com `code` igual a `NOT_FOUND`

#### Scenario: Rota inexistente sem sessão
- **WHEN** o cliente chama, sem sessão, uma rota que não existe
- **THEN** a resposta é 401 no formato de problema, igual à de uma rota que existe

#### Scenario: Método não aceito
- **WHEN** o cliente usa um método que a rota não aceita
- **THEN** a resposta é 405, com `code` igual a `METHOD_NOT_ALLOWED`
