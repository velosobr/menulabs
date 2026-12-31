# accounts Specification

## Purpose

Permite que o lojista crie a própria conta com e-mail e senha, e protege a senha mesmo se o banco vazar.

## Requirements

### Requirement: Cadastro com e-mail e senha
O backend SHALL criar uma conta com nome, e-mail e senha e já devolver uma sessão, sem exigir a confirmação do e-mail.

#### Scenario: Conta nova
- **WHEN** a pessoa envia nome, e-mail e senha válidos
- **THEN** a resposta é 201, com uma sessão que já funciona

#### Scenario: E-mail já usado
- **WHEN** o e-mail já tem conta, mesmo com maiúsculas diferentes
- **THEN** a resposta é 409, com `code` igual a `EMAIL_UNAVAILABLE`, e a conta existente não muda

#### Scenario: Dois cadastros ao mesmo tempo
- **WHEN** duas requisições cadastram o mesmo e-mail juntas
- **THEN** uma cria a conta e a outra recebe 409

### Requirement: Regra da senha
A senha SHALL ter de 8 a 128 caracteres, sem exigir tipos de caractere, e MUST NOT ser uma das mais usadas nem o próprio e-mail.

#### Scenario: Senha comum
- **WHEN** a pessoa escolhe `12345678`
- **THEN** a resposta é 400, com `PASSWORD_TOO_COMMON` no campo `password`

#### Scenario: Senha longa
- **WHEN** duas senhas de 100 caracteres só diferem no último
- **THEN** uma não entra no lugar da outra

### Requirement: Senha guardada só como resumo
O backend MUST NOT guardar a senha nem algo que permita recuperá-la, e contas com a mesma senha SHALL ter resumos diferentes.

#### Scenario: Leitura do banco
- **WHEN** alguém lê as tabelas de contas
- **THEN** não encontra a senha nem descobre quem usa a mesma

### Requirement: Consulta da própria conta
Uma pessoa com sessão SHALL poder ver nome, e-mail e as lojas que pode usar, com o nome de cada loja e o papel nela. Uma conta SHALL poder ter nenhuma, uma ou várias lojas.

#### Scenario: Conta sem loja
- **WHEN** a pessoa acabou de se cadastrar
- **THEN** a lista de lojas vem vazia

#### Scenario: Duas lojas
- **WHEN** a conta é dona de duas lojas
- **THEN** as duas aparecem com o nome atual, e nenhuma de outra conta
