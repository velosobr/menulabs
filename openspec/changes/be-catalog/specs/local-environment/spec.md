# Spec Delta

## ADDED Requirements

### Requirement: Cardápio das lojas de exemplo
No ambiente local, cada loja de exemplo SHALL ter um cardápio que pode ser pedido, igual ao que o site mostra.

#### Scenario: Site e backend iguais
- **WHEN** o ambiente local está no ar
- **THEN** todo produto do site existe no backend, com o mesmo nome, descrição, categoria e preço

#### Scenario: Banco de antes do cardápio
- **WHEN** a pessoa sobe o ambiente com um banco que tem as lojas e não tem cardápio
- **THEN** as lojas recebem o cardápio de exemplo

#### Scenario: Cardápio alterado
- **WHEN** a pessoa muda o cardápio de uma loja de exemplo e sobe o ambiente de novo
- **THEN** a mudança continua
