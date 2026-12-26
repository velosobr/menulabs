# Spec Delta

## ADDED Requirements

### Requirement: Erro no rastreamento sem texto
O rastreamento SHALL registrar que houve erro e MUST NOT guardar a mensagem nem a pilha da exceção.

#### Scenario: Exceção em um filtro
- **WHEN** um filtro lança uma exceção com um e-mail na mensagem
- **THEN** o rastreamento mostra o erro sem o e-mail
