# Spec Delta

## MODIFIED Requirements

### Requirement: Nova autenticação para ações sensíveis
Uma ação sensível SHALL exigir que a senha tenha sido digitada nos últimos 5 minutos. Sem isso, SHALL responder 403, com `code` igual a `REAUTHENTICATION_REQUIRED`.

#### Scenario: Senha confirmada
- **WHEN** a pessoa confirma a senha e repete a ação com o novo token de acesso
- **THEN** a ação é aceita, e o refresh token continua o mesmo

#### Scenario: Senha errada na confirmação
- **WHEN** a senha enviada na confirmação está errada
- **THEN** a resposta é 422, com `INVALID_CREDENTIALS`, e a sessão continua

#### Scenario: Renovação não conta
- **WHEN** o token de acesso foi só renovado, mais de 5 minutos depois da senha
- **THEN** a ação sensível é recusada

#### Scenario: Ação sensível sem sessão
- **WHEN** uma ação sensível é chamada sem token
- **THEN** a resposta é 401
