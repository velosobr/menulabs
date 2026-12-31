# Spec Delta

## MODIFIED Requirements

### Requirement: Escolha do destaque
A loja SHALL poder destacar no máximo um produto por categoria, também com edições simultâneas, e o sistema MUST NOT escolher um destaque por ela.

#### Scenario: Troca do destaque
- **WHEN** a loja destaca um produto em uma categoria que já tem destaque
- **THEN** o novo substitui o anterior

#### Scenario: Destaques simultâneos
- **WHEN** várias telas destacam produtos diferentes da mesma categoria ao mesmo tempo
- **THEN** todas as edições são aceitas, e só um produto fica em destaque

#### Scenario: Editor aberto no destaque anterior
- **GIVEN** o produto em destaque aberto no editor
- **WHEN** outra tela destaca outro produto da categoria, e o editor salva
- **THEN** a resposta é 409, com `EDIT_CONFLICT`

#### Scenario: Nenhum destaque
- **WHEN** a loja não escolheu um destaque
- **THEN** todos os produtos da categoria aparecem com o mesmo tamanho

#### Scenario: Produto muda de categoria
- **WHEN** o produto em destaque vai para outra categoria
- **THEN** ele deixa de ser destaque
