# request-limits Specification

## Purpose

Limita tentativas de adivinhar senhas, descobrir contas e encher uma loja de pedidos falsos, sem bloquear pessoas diferentes que dividem a mesma rede.

## Requirements

### Requirement: Erros de senha limitados por conta e por rede
O login SHALL aceitar 5 senhas erradas seguidas para um e-mail a partir de uma rede, e depois uma por minuto. Um login certo MUST NOT gastar tentativa, e o mesmo limite SHALL valer com ou sem conta para o e-mail.

#### Scenario: Senha errada demais
- **WHEN** a sexta senha errada seguida chega da mesma rede para o mesmo e-mail
- **THEN** a resposta é 429, com `TOO_MANY_REQUESTS` e `Retry-After` em segundos, e o backend não é chamado

#### Scenario: Outra pessoa na mesma rede móvel
- **WHEN** alguém é bloqueado, e outra pessoa da mesma rede entra na própria conta
- **THEN** ela entra

#### Scenario: Insistência de quem está bloqueado
- **WHEN** alguém bloqueado continua tentando sem parar
- **THEN** essas tentativas não gastam o limite da rede

#### Scenario: Dono em outra rede
- **WHEN** alguém erra a senha de uma conta até ser bloqueado
- **THEN** o dono entra normalmente a partir de outra rede

#### Scenario: Maiúsculas e espaços no e-mail
- **WHEN** as tentativas trocam maiúsculas ou espaços do e-mail
- **THEN** todas contam para a mesma conta

#### Scenario: Tentativas ao mesmo tempo
- **WHEN** muitas senhas erradas chegam juntas
- **THEN** o backend confere no máximo 5

### Requirement: Limite amplo contra ataques distribuídos
O login SHALL limitar também os erros de uma conta somando todas as redes, em 50, e as tentativas de uma rede somando todas as contas, em 100.

#### Scenario: Muitas contas a partir de uma rede
- **WHEN** uma rede tenta a mesma senha em mais de 100 contas seguidas
- **THEN** as seguintes recebem 429

#### Scenario: Uma conta a partir de muitas redes
- **WHEN** 50 senhas erradas chegam para uma conta de redes diferentes
- **THEN** a seguinte recebe 429, seja qual for a rede

### Requirement: Cadastro limitado
O cadastro SHALL aceitar 20 respostas seguidas que revelem se um e-mail tem conta por rede, e depois uma a cada 3 minutos. Uma recusa por campo inválido MUST NOT gastar tentativa.

#### Scenario: Busca por e-mails com conta
- **WHEN** uma rede testa mais de 20 e-mails no cadastro
- **THEN** os seguintes recebem 429

#### Scenario: Senha fraca corrigida
- **WHEN** a pessoa tem a senha recusada várias vezes
- **THEN** ela ainda consegue se cadastrar

### Requirement: Confirmação de senha limitada
A confirmação da senha SHALL aceitar 5 erros seguidos por conta, e depois um por minuto, seja qual for o token de acesso ou a rede.

#### Scenario: Token renovado entre as tentativas
- **WHEN** alguém com a sessão aberta troca o token de acesso entre os erros
- **THEN** a contagem continua a mesma

### Requirement: Pedidos limitados por rede e loja
A criação de pedido SHALL aceitar 30 pedidos seguidos da mesma rede para a mesma loja, e depois um a cada 15 segundos.

#### Scenario: Pedidos falsos em massa
- **WHEN** uma rede envia mais de 30 pedidos seguidos a uma loja
- **THEN** os seguintes recebem 429, e o backend não é chamado

#### Scenario: Outra loja
- **WHEN** a rede bloqueada em uma loja pede em outra
- **THEN** o pedido é aceito

### Requirement: Consulta de status limitada
A consulta de um pedido pelo código SHALL aceitar 600 consultas seguidas por rede, e depois 10 por segundo.

#### Scenario: Consultas em excesso
- **WHEN** uma rede passa desse limite
- **THEN** a resposta é 429

### Requirement: Rede que o cliente não escolhe
O BFF SHALL identificar a rede pelo endereço da conexão. Um cabeçalho que informa outro endereço SHALL valer só quando a conexão vem de um proxy declarado na configuração, e só o trecho que esse proxy acrescentou. Em IPv6, os 64 primeiros bits SHALL contar como uma rede.

#### Scenario: Cabeçalho forjado
- **WHEN** o cliente troca `X-Forwarded-For`, `Forwarded` ou `X-Real-IP` a cada tentativa
- **THEN** a contagem continua a mesma

#### Scenario: Cabeçalho forjado atrás do proxy
- **WHEN** o cliente envia um `X-Forwarded-For` próprio, e o proxy declarado acrescenta o endereço real
- **THEN** só o endereço acrescentado pelo proxy conta

### Requirement: Contagem sem dado pessoal e com tamanho limitado
A contagem SHALL ficar na memória, com tamanho máximo, e MUST NOT guardar e-mail ou endereço em texto. Ao atingir o máximo, SHALL descartar primeiro quem está mais longe do bloqueio.

#### Scenario: Muitas chaves inventadas
- **WHEN** alguém inventa e-mails para encher a contagem
- **THEN** quem já estava bloqueado continua bloqueado

### Requirement: Recuperação limitada por rede
O BFF SHALL aceitar 20 pedidos de link seguidos por rede e 20 links inválidos seguidos por rede, e depois um de cada a cada 3 minutos. Campo inválido e falha do backend MUST NOT gastar tentativa.

#### Scenario: Pedidos em massa
- **WHEN** uma rede pede links para mais de 20 e-mails seguidos, com ou sem conta
- **THEN** os seguintes recebem 429, com `Retry-After`, e outra rede continua pedindo

#### Scenario: Links inventados
- **WHEN** uma rede tenta mais de 20 links inválidos seguidos
- **THEN** os seguintes recebem 429

#### Scenario: Senha recusada
- **WHEN** a pessoa tem a senha nova recusada várias vezes
- **THEN** ela ainda consegue trocá-la
