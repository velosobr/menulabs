# store-blocking Specification

## Purpose

Permite que a plataforma pare uma loja na hora, em todas as rotas, sem apagar nada e sem que o lojista possa desfazer.

## Requirements

### Requirement: Loja bloqueada não atende o público
Uma loja bloqueada SHALL responder 404 em toda rota pública dela, igual a uma loja que não existe, e MUST NOT aceitar pedido.

#### Scenario: Pedido novo
- **WHEN** um cliente envia um pedido a uma loja bloqueada
- **THEN** a resposta é 404, e nada é gravado

#### Scenario: Link e cardápio
- **WHEN** alguém procura a loja pelo link atual, por um antigo ou pelo cardápio
- **THEN** a resposta é 404

#### Scenario: Rota nova
- **WHEN** um módulo acrescenta uma rota de loja sem declarar nada sobre bloqueio
- **THEN** ela também recusa a loja bloqueada

### Requirement: Painel fechado para a loja bloqueada
Quem tem vínculo com a loja bloqueada SHALL receber 403, com `STORE_BLOCKED`, em toda rota dela, e o painel e o app SHALL dizer que a loja foi bloqueada, que nada foi apagado e que há um e-mail para os donos. Quem não tem vínculo SHALL continuar recebendo 404. A loja SHALL continuar na lista da conta.

#### Scenario: Dona da loja
- **WHEN** a dona pede a fila ou muda o cardápio
- **THEN** a resposta é 403, com `STORE_BLOCKED`, e nada muda

#### Scenario: App aberto na fila
- **WHEN** a loja é bloqueada com a fila aberta no app
- **THEN** o app mostra a mensagem da loja bloqueada e para de reconectar até a pessoa tentar de novo

#### Scenario: Conta sem vínculo
- **WHEN** outra conta pede a fila da loja bloqueada
- **THEN** a resposta é 404, sem revelar o bloqueio

#### Scenario: Outra loja da mesma conta
- **WHEN** a dona tem outra loja
- **THEN** ela continua funcionando

### Requirement: Canal ao vivo encerrado
O canal aberto de uma loja SHALL terminar em até 5 segundos depois do bloqueio.

#### Scenario: Painel conectado
- **WHEN** a loja é bloqueada com o canal aberto
- **THEN** o canal termina, e reconectar recebe 403

### Requirement: Nada apagado pelo bloqueio
O bloqueio MUST NOT mudar pedidos, cardápio, perfil nem links, e o desbloqueio SHALL devolver tudo como estava.

#### Scenario: Pedido em andamento
- **WHEN** a loja é bloqueada com pedidos em andamento e depois liberada
- **THEN** a fila traz os mesmos pedidos, nos mesmos estados

#### Scenario: Link da loja bloqueada
- **WHEN** alguém tenta criar uma loja com o link de uma bloqueada
- **THEN** a resposta é 409, com `SLUG_UNAVAILABLE`

### Requirement: Bloqueio independente da pausa
O lojista MUST NOT conseguir desfazer o bloqueio, e bloquear ou liberar MUST NOT mudar o que ele configurou.

#### Scenario: Bloqueio repetido
- **WHEN** a loja já está bloqueada, inclusive com dois pedidos simultâneos
- **THEN** só um bloqueio acontece, e o outro recebe 409, com `STORE_ALREADY_BLOCKED`

#### Scenario: Liberação repetida
- **WHEN** a loja não está bloqueada
- **THEN** a resposta é 409, com `STORE_NOT_BLOCKED`

### Requirement: Donos avisados
Os donos SHALL receber um e-mail quando a loja é bloqueada e quando é liberada, sem o motivo e sem texto escrito por terceiros. Falha no envio MUST NOT impedir a operação.

#### Scenario: Loja bloqueada
- **WHEN** o administrador bloqueia a loja
- **THEN** cada dono recebe um e-mail que diz o que parou e que nada foi apagado

#### Scenario: E-mail fora do ar
- **WHEN** o servidor de e-mail falha
- **THEN** a loja fica bloqueada do mesmo jeito
