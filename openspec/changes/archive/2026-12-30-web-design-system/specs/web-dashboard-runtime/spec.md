# Spec Delta

## ADDED Requirements

### Requirement: Catálogo fora da produção
O painel publicado MUST NOT ter o catálogo de componentes, os exemplos dele nem os estilos que só ele usa.

#### Scenario: Catálogo incluído por engano
- **WHEN** o build publicado contém uma parte do catálogo
- **THEN** o CI falha
