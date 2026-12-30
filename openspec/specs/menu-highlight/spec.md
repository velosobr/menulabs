# menu-highlight Specification

## Purpose

Define como a loja destaca um produto em cada categoria do cardápio e como ele aparece no site.

## Requirements

### Requirement: Escolha do destaque
A loja SHALL poder destacar no máximo um produto por categoria, e o sistema MUST NOT escolher um destaque por ela.

#### Scenario: Troca do destaque
- **WHEN** a loja destaca um produto em uma categoria que já tem destaque
- **THEN** o novo substitui o anterior

#### Scenario: Nenhum destaque
- **WHEN** a loja não escolheu um destaque
- **THEN** todos os produtos da categoria aparecem com o mesmo tamanho

#### Scenario: Produto muda de categoria
- **WHEN** o produto em destaque vai para outra categoria
- **THEN** ele deixa de ser destaque

### Requirement: Apresentação do destaque
O produto em destaque SHALL aparecer primeiro na categoria, com a foto grande, sem mudar preço nem regra do pedido.

#### Scenario: Produto sem foto
- **WHEN** o produto em destaque não tem foto
- **THEN** ele aparece primeiro, no tamanho comum

#### Scenario: Produto esgotado
- **WHEN** o produto em destaque está esgotado
- **THEN** ele aparece como os outros e volta ao destaque quando ficar disponível
