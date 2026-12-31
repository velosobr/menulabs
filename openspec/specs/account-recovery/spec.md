# account-recovery Specification

## Purpose

Permite que o lojista volte a entrar quando esquece a senha, sem revelar quem tem conta e sem dar a outra pessoa um caminho para a loja.

## Requirements

### Requirement: Pedido sem revelar contas
O pedido de recuperação SHALL responder 202, sem corpo, da mesma forma e no mesmo tempo, com ou sem conta para o e-mail. O tempo da resposta MUST NOT depender do envio.

#### Scenario: E-mail com conta
- **WHEN** a pessoa pede o link com o e-mail da conta, mesmo com maiúsculas diferentes
- **THEN** a resposta é 202, e um e-mail com o link chega a esse endereço

#### Scenario: E-mail sem conta
- **WHEN** o e-mail não tem conta
- **THEN** a resposta é igual, e nenhum e-mail é enviado

#### Scenario: Envio lento ou com falha
- **WHEN** o servidor de e-mail demora ou recusa a mensagem
- **THEN** a resposta é igual e não espera

#### Scenario: E-mail inválido
- **WHEN** o texto enviado não é um e-mail
- **THEN** a resposta é 400, com o campo `email`

### Requirement: Link de uso único com prazo
O link SHALL valer 1 hora e uma única troca de senha. Link vencido, usado, alterado ou desconhecido SHALL receber 422, com `code` igual a `RESET_TOKEN_INVALID`.

#### Scenario: Link usado duas vezes
- **WHEN** alguém usa o link depois de a senha ter sido trocada com ele
- **THEN** a resposta é 422, e a senha não muda

#### Scenario: Link vencido
- **WHEN** passou mais de 1 hora do pedido
- **THEN** a resposta é 422, e a senha não muda

#### Scenario: Dois usos ao mesmo tempo
- **WHEN** duas requisições usam o mesmo link juntas
- **THEN** só uma troca a senha

### Requirement: Links anteriores
Um pedido novo MUST NOT invalidar o link anterior. A troca da senha SHALL invalidar todos os links da conta.

#### Scenario: E-mails fora de ordem
- **WHEN** a pessoa pede dois links e abre o primeiro
- **THEN** ele funciona, e o segundo deixa de valer depois da troca

### Requirement: Limite de e-mails por conta
Uma conta SHALL ter no máximo 3 links válidos. Acima disso o pedido SHALL receber a mesma resposta, sem outro e-mail, e os links já enviados SHALL continuar valendo.

#### Scenario: Pedidos seguidos
- **WHEN** alguém pede o link muitas vezes para o mesmo e-mail, inclusive ao mesmo tempo
- **THEN** chegam no máximo 3 e-mails em 1 hora, e todos os links funcionam

#### Scenario: Envio que falhou
- **WHEN** o e-mail não pôde ser enviado
- **THEN** o link é descartado e não conta no limite

### Requirement: Troca da senha
A troca SHALL seguir a regra de senha do cadastro e responder 204, sem abrir uma sessão. Uma senha recusada MUST NOT gastar o link.

#### Scenario: Senha trocada
- **WHEN** a pessoa envia um link válido e uma senha aceita
- **THEN** ela entra com a senha nova, e a antiga é recusada

#### Scenario: Senha comum
- **WHEN** a senha é uma das mais usadas ou o próprio e-mail
- **THEN** a resposta é 400, com `PASSWORD_TOO_COMMON` no campo `newPassword`, e o link continua valendo

### Requirement: Link guardado só como resumo
O backend MUST NOT guardar o link nem algo que permita refazê-lo.

#### Scenario: Leitura do banco
- **WHEN** alguém usa como token qualquer valor lido do banco
- **THEN** a resposta é 422

### Requirement: E-mail sem texto de terceiros
O e-mail SHALL dizer quanto tempo o link vale e o que fazer se a pessoa não o pediu, com versão em texto simples. MUST NOT mostrar o nome da conta, porque quem cadastra o escolhe.

#### Scenario: Conta criada com o e-mail de outra pessoa
- **WHEN** o nome da conta contém um endereço malicioso
- **THEN** ele não aparece no e-mail
