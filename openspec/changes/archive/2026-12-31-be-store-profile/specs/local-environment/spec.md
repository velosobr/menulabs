# Spec Delta

## ADDED Requirements

### Requirement: Lojas de exemplo
O ambiente local SHALL subir com as lojas Brasa 27 e Massa da Praça e com uma conta documentada que é dona das duas. Fora dele, nenhuma das três MUST existir.

#### Scenario: Banco vazio
- **WHEN** a pessoa sobe o ambiente local pela primeira vez
- **THEN** a conta de exemplo entra e vê as duas lojas

#### Scenario: Banco já usado
- **WHEN** a pessoa sobe o ambiente de novo, depois de mudar uma loja de exemplo
- **THEN** a subida funciona, e a mudança continua

#### Scenario: Fora do ambiente local
- **WHEN** o backend sobe fora do ambiente local
- **THEN** a conta e as lojas de exemplo não são criadas

#### Scenario: Site e backend iguais
- **WHEN** o ambiente local está no ar
- **THEN** o link de cada loja de exemplo no site leva à mesma loja no backend
