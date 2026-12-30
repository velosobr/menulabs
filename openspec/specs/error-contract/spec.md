# error-contract Specification

## Purpose

Dá a todos os erros do backend o mesmo formato, com códigos estáveis que os clientes traduzem.

## Requirements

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

### Requirement: Vários erros de uma vez
Uma resposta SHALL poder listar vários erros, cada um com `code`, `path` e `params`, no formato de `domain-examples`.

#### Scenario: Dois campos inválidos
- **WHEN** o corpo tem dois campos inválidos
- **THEN** a resposta é 400, com `code` igual a `VALIDATION_FAILED` e os dois campos na lista

### Requirement: Erro sem texto nem dado recebido
A resposta de erro MUST NOT conter texto para o usuário, detalhes internos nem valores enviados pelo cliente.

#### Scenario: Corpo inválido
- **WHEN** o cliente envia um corpo que não pode ser lido
- **THEN** a resposta não repete nenhuma parte dele

#### Scenario: Falha inesperada
- **WHEN** ocorre uma falha não prevista
- **THEN** a resposta é 500, com `code` igual a `INTERNAL_ERROR` e sem a mensagem interna

### Requirement: Erro de regra do domínio
Uma requisição bem formada que viola regras do domínio SHALL receber 422, com `code` igual a `RULE_VIOLATION` e cada problema em `errors`, com `code`, `path` e `params`.

#### Scenario: Regra com valores
- **WHEN** o total enviado é diferente do calculado
- **THEN** o problema traz `TOTAL_CHANGED`, o campo `expectedTotal` e os dois valores
