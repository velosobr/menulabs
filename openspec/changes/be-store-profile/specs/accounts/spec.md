# Spec Delta

## MODIFIED Requirements

### Requirement: Consulta da própria conta
Uma pessoa com sessão SHALL poder ver nome, e-mail e as lojas que pode usar, com o nome de cada loja e o papel nela. Uma conta SHALL poder ter nenhuma, uma ou várias lojas.

#### Scenario: Conta sem loja
- **WHEN** a pessoa acabou de se cadastrar
- **THEN** a lista de lojas vem vazia

#### Scenario: Duas lojas
- **WHEN** a conta é dona de duas lojas
- **THEN** as duas aparecem com o nome atual, e nenhuma de outra conta
