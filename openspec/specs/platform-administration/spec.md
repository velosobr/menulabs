# platform-administration Specification

## Purpose

Permite que quem opera a plataforma ajude pessoas e consulte lojas sem mexer direto no banco, com registro de tudo e sem abrir caminho para golpe.

## Requirements

### Requirement: Administrador definido na configuração do servidor
As operações administrativas SHALL aceitar somente contas cujo identificador está na configuração do servidor. Nenhuma rota SHALL tornar uma conta administradora. Sem configuração, todas as operações SHALL ser recusadas.

#### Scenario: Conta comum
- **WHEN** uma conta que não é administradora chama qualquer operação, mesmo sendo dona de uma loja
- **THEN** a resposta é 403, com `FORBIDDEN`, e nada muda

#### Scenario: Sem sessão
- **WHEN** a operação chega sem token
- **THEN** a resposta é 401

#### Scenario: Identificador inválido na configuração
- **WHEN** a configuração traz algo que não é um identificador
- **THEN** o backend não sobe

### Requirement: Senha recente em toda operação
Toda operação administrativa, inclusive consulta, SHALL exigir a senha digitada nos últimos 5 minutos.

#### Scenario: Sessão antiga
- **WHEN** o administrador usa uma sessão com a senha digitada há mais de 5 minutos
- **THEN** a resposta é 403, com `REAUTHENTICATION_REQUIRED`

### Requirement: Registro de cada operação
Toda operação que muda algo ou envia um e-mail SHALL ser registrada na mesma transação, com momento, administrador, tipo, alvo e, no bloqueio, o motivo. Se o registro falhar, a operação MUST NOT acontecer.

#### Scenario: Operação registrada
- **WHEN** o administrador bloqueia uma loja
- **THEN** o registro mostra quem, quando, qual loja e por quê

#### Scenario: Registro que falha
- **WHEN** o banco recusa o registro
- **THEN** a loja continua como estava, e nenhum e-mail sai

#### Scenario: Operação que não muda nada
- **WHEN** a operação é recusada, ou a loja já está no estado pedido
- **THEN** nada é registrado

### Requirement: Registro sem dado pessoal
O registro SHALL guardar somente identificadores e valores de listas fechadas. MUST NOT guardar nome, e-mail, link nem texto livre.

#### Scenario: Ajuda a uma pessoa
- **WHEN** o administrador envia um link de recuperação
- **THEN** o registro traz o identificador da conta, sem o e-mail

### Requirement: Registro que não muda
O banco SHALL recusar alterar, apagar ou esvaziar o registro, tanto para o usuário da aplicação quanto para o dono das tabelas.

#### Scenario: Usuário da aplicação
- **WHEN** a aplicação tenta alterar ou apagar uma linha
- **THEN** o banco recusa por falta de permissão

#### Scenario: Dono das tabelas
- **WHEN** o usuário das migrações tenta alterar, apagar ou esvaziar o registro
- **THEN** o banco recusa

### Requirement: Link de recuperação a pedido
O administrador SHALL poder enviar o link de recuperação ao e-mail da conta, com os mesmos limites do pedido comum. A resposta MUST NOT mostrar o link.

#### Scenario: Conta existente
- **WHEN** o administrador informa o e-mail da conta
- **THEN** o link chega a esse endereço, e a resposta não o traz

#### Scenario: E-mail sem conta
- **WHEN** nenhuma conta usa o e-mail
- **THEN** a resposta é 404, e nada é registrado

### Requirement: Troca de e-mail em duas etapas
O administrador SHALL poder trocar o e-mail de uma conta em duas etapas, com pelo menos 3 dias entre elas. A primeira SHALL avisar o endereço atual.

#### Scenario: Primeira etapa
- **WHEN** o administrador pede a troca
- **THEN** o endereço atual recebe um aviso, sem o endereço novo, e a conta continua igual

#### Scenario: Antes do prazo
- **WHEN** o administrador tenta concluir antes de 3 dias
- **THEN** a resposta é 409, com `EMAIL_CHANGE_TOO_EARLY`, e a conta continua igual

#### Scenario: Depois do prazo
- **WHEN** o administrador conclui a troca
- **THEN** o e-mail muda, todas as sessões e links antigos deixam de valer, e um link de recuperação chega ao endereço novo

#### Scenario: Endereço novo em uso
- **WHEN** o endereço novo já tem conta, no pedido ou na conclusão
- **THEN** a resposta é 409, com `EMAIL_UNAVAILABLE`, e nada muda

### Requirement: Dono consegue impedir a troca de e-mail
Trocar a senha pelo link de recuperação SHALL cancelar uma troca de e-mail pendente, porque prova que o endereço atual ainda é da pessoa. O administrador SHALL poder cancelar também.

#### Scenario: Pedido feito por um golpista
- **WHEN** a dona recebe o aviso e cria uma senha nova por "Esqueci minha senha"
- **THEN** a troca pendente deixa de existir, e concluir responde 404

### Requirement: Operações por script
Um script documentado SHALL executar todas as operações, sem mostrar senha nem token e sem recebê-los como argumento. Uma recusa SHALL terminar com erro.

#### Scenario: Loja bloqueada pelo script
- **WHEN** o administrador executa o bloqueio
- **THEN** o script mostra o resultado, encerra a própria sessão e termina com sucesso

#### Scenario: Conta comum no script
- **WHEN** uma conta comum executa o bloqueio
- **THEN** o script mostra 403 e termina com erro
