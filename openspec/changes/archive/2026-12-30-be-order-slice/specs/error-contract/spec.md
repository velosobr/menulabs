# Spec Delta

## ADDED Requirements

### Requirement: Erro de regra do domínio
Uma requisição bem formada que viola regras do domínio SHALL receber 422, com `code` igual a `RULE_VIOLATION` e cada problema em `errors`, com `code`, `path` e `params`.

#### Scenario: Regra com valores
- **WHEN** o total enviado é diferente do calculado
- **THEN** o problema traz `TOTAL_CHANGED`, o campo `expectedTotal` e os dois valores
