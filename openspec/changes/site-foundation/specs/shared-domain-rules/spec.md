# Spec Delta

## MODIFIED Requirements

### Requirement: Implementação única em Kotlin
O preço do produto, o total do pedido, as transições de estado, as cores da loja e o monograma SHALL ter uma única implementação em Kotlin, usada pelas aplicações em Kotlin que precisam deles.

#### Scenario: Mesma escolha no app e no backend
- **WHEN** o app e o backend recebem a mesma escolha, o mesmo cardápio e a mesma configuração
- **THEN** os dois chegam ao mesmo resultado ou aos mesmos erros

#### Scenario: Cor da loja
- **WHEN** uma aplicação em Kotlin precisa das cores de uma loja
- **THEN** ela obtém o resultado previsto nos exemplos do domínio
