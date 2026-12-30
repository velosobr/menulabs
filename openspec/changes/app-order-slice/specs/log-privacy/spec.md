# Spec Delta

## ADDED Requirements

### Requirement: Dados do pedido fora do log do app
Nome, telefone e endereço do cliente MUST NOT ser escritos no log do app, inclusive quando a leitura de um pedido falha. O app MUST NOT guardar pedidos no aparelho.

#### Scenario: Pedido ilegível
- **WHEN** o app recebe um pedido que não consegue ler
- **THEN** nada do conteúdo dele aparece na saída do app
