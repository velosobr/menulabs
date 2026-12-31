# sessions Specification

## Purpose

Mantém o lojista conectado durante o serviço, inclusive em rede ruim, e limita o estrago de um token copiado.

## Requirements

### Requirement: Login sem revelar contas
O login SHALL responder da mesma forma, inclusive no tempo, quando o e-mail não existe e quando a senha está errada.

#### Scenario: Dados certos
- **WHEN** e-mail e senha conferem
- **THEN** a resposta é 200, com token de acesso, validade em segundos e refresh token

#### Scenario: E-mail sem conta
- **WHEN** o e-mail não tem conta
- **THEN** a resposta é igual à de senha errada: 422, com `code` igual a `INVALID_CREDENTIALS`, e a senha enviada também é calculada

### Requirement: Token de acesso curto
O token de acesso SHALL valer 15 minutos e MUST NOT conter dado pessoal. Token ausente, alterado, vencido ou de sessão encerrada SHALL receber 401, com `code` igual a `UNAUTHORIZED`.

#### Scenario: Token vencido
- **WHEN** uma requisição usa um token de acesso vencido
- **THEN** a resposta é 401

#### Scenario: Token alterado ou sem assinatura
- **WHEN** o conteúdo do token muda, ou ele vem assinado com outra chave ou sem assinatura
- **THEN** a resposta é 401

#### Scenario: Sessão encerrada
- **WHEN** a sessão termina antes de o token de acesso vencer
- **THEN** o token deixa de valer na hora

### Requirement: Renovação com troca do refresh token
Cada renovação SHALL devolver um token de acesso e um refresh token novos. A sessão SHALL durar até 60 dias sem uso, contados da última renovação, sem prazo máximo.

#### Scenario: Celular de balcão
- **WHEN** o aparelho renova a sessão ao menos uma vez a cada 60 dias
- **THEN** ninguém precisa digitar a senha de novo

#### Scenario: Aparelho parado
- **WHEN** passam 60 dias sem renovação
- **THEN** a renovação recebe 401

#### Scenario: Token de acesso vencido na renovação
- **WHEN** a renovação chega junto com um token de acesso vencido
- **THEN** ela funciona

### Requirement: Resposta de renovação perdida
Um refresh token já usado SHALL continuar aceito até que o seguinte seja usado, para que uma resposta perdida não desconecte o aparelho.

#### Scenario: Conexão cai na resposta
- **WHEN** o aparelho renova, não recebe a resposta e repete com o mesmo token
- **THEN** ele recebe uma sessão válida

#### Scenario: Duas abas ao mesmo tempo
- **WHEN** duas requisições renovam juntas com o mesmo token
- **THEN** as duas funcionam

### Requirement: Refresh token reutilizado
Um refresh token usado depois de o seguinte já ter sido usado MUST NOT valer e SHALL encerrar a sessão, porque há duas cópias em uso.

#### Scenario: Token copiado
- **WHEN** alguém usa um refresh token antigo de uma sessão que já avançou
- **THEN** a resposta é 401, e nenhum token daquela sessão vale mais

#### Scenario: Outros aparelhos
- **WHEN** uma sessão termina por reutilização
- **THEN** as outras sessões da conta continuam

### Requirement: Encerramento da sessão
A pessoa SHALL poder encerrar a sessão do aparelho com o refresh token, e a resposta SHALL ser a mesma quando a sessão já terminou.

#### Scenario: Saída repetida
- **WHEN** o aparelho pede para sair duas vezes, ou com um token desconhecido
- **THEN** a resposta é 204

### Requirement: Refresh token guardado só como resumo
O backend MUST NOT guardar refresh tokens de forma que possam ser usados por quem lê o banco.

#### Scenario: Leitura do banco
- **WHEN** alguém usa como refresh token qualquer valor lido do banco
- **THEN** a resposta é 401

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

### Requirement: Troca de senha encerra as sessões
A troca da senha pela recuperação SHALL encerrar na hora todas as sessões da conta, em todos os aparelhos.

#### Scenario: Aparelho que já tinha entrado
- **WHEN** a senha é trocada
- **THEN** o token de acesso e o refresh token de qualquer sessão anterior recebem 401

#### Scenario: Fila aberta
- **WHEN** a senha é trocada com o canal de tempo real aberto
- **THEN** o canal termina

#### Scenario: Login em andamento
- **WHEN** a senha é trocada enquanto um login com a senha antiga é conferido
- **THEN** o login recebe a resposta de senha errada, e nenhuma sessão fica aberta

#### Scenario: Outra conta
- **WHEN** uma conta troca a senha
- **THEN** as sessões das outras contas continuam
