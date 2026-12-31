# shared-domain-rules Specification

## ADDED Requirements

### Requirement: Mesmos exemplos no navegador
A prévia do total do pedido no navegador SHALL rodar todos os casos de total do pedido que a implementação em Kotlin roda, com os mesmos resultados.

#### Scenario: Total diferente do Kotlin
- **WHEN** a prévia dá um total ou um erro diferente do exemplo
- **THEN** o CI falha e mostra o identificador do caso
