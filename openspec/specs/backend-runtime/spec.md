# backend-runtime Specification

## Purpose

Define como o backend sobe, prepara o banco, informa sua saúde e é executado localmente.

## Requirements

### Requirement: Banco migrado na subida
O backend SHALL aplicar as migrações pendentes antes de aceitar requisições e falhar na subida se alguma falhar.

#### Scenario: Banco vazio
- **WHEN** o backend sobe com um banco vazio
- **THEN** as migrações são aplicadas e registradas

#### Scenario: Segunda subida
- **WHEN** o backend sobe com o banco já migrado
- **THEN** nenhuma migração é aplicada de novo

### Requirement: Schema padrão restrito
A migração inicial SHALL retirar de todos os usuários o acesso implícito ao schema `public`.

#### Scenario: Usuário novo
- **WHEN** um usuário do banco sem permissões concedidas tenta usar o schema `public`
- **THEN** o banco nega o acesso

### Requirement: Saúde da aplicação
O backend SHALL informar separadamente se está vivo e se está pronto, e só MUST estar pronto com o banco acessível.

#### Scenario: Banco fora do ar
- **WHEN** o banco fica inacessível
- **THEN** o backend continua vivo e deixa de estar pronto

### Requirement: Conexão obrigatória
O backend SHALL falhar na subida quando a conexão com o banco não estiver configurada.

#### Scenario: Sem endereço do banco
- **WHEN** o backend sobe sem endereço do banco e fora do ambiente local
- **THEN** a subida falha com uma mensagem que aponta a configuração ausente

### Requirement: Documentação só no ambiente local
A documentação navegável da API SHALL estar disponível no ambiente local e desligada por padrão.

#### Scenario: Fora do ambiente local
- **WHEN** alguém acessa a documentação fora do ambiente local
- **THEN** a resposta é 404

### Requirement: Ambiente completo com um comando
Um comando documentado SHALL subir banco e backend e terminar com sucesso somente quando os dois estiverem prontos, sem exigir Java na máquina.

#### Scenario: Clone novo
- **WHEN** a pessoa roda o comando em um clone novo, só com Docker
- **THEN** o comando termina com o backend pronto

#### Scenario: Backend que não fica pronto
- **WHEN** o backend não consegue acessar o banco
- **THEN** o comando falha

### Requirement: Usuários do banco separados
O backend SHALL migrar o banco com um usuário e operar com outro, que só lê e grava as linhas permitidas e MUST NOT criar, alterar ou possuir estruturas do banco.

#### Scenario: Mudança de estrutura pela aplicação
- **WHEN** o usuário da aplicação tenta criar, alterar ou esvaziar uma tabela
- **THEN** o banco nega

#### Scenario: Migração sem usuário próprio
- **WHEN** o backend sobe sem o usuário das migrações configurado
- **THEN** a subida falha com uma mensagem que aponta a configuração ausente

### Requirement: Subida recusada com usuário privilegiado
O backend SHALL falhar na subida quando o usuário da aplicação puder contornar o isolamento entre lojas, diretamente ou assumindo outro usuário.

#### Scenario: Administrador ou dono do banco
- **WHEN** a aplicação está configurada com o administrador ou com o usuário das migrações
- **THEN** a subida falha com uma mensagem que explica o motivo

#### Scenario: Privilégio por participação
- **WHEN** o usuário da aplicação participa de outro que ignora o isolamento ou é dono de tabelas
- **THEN** a subida falha

#### Scenario: Loja padrão no banco
- **WHEN** o banco declara uma loja padrão para as conexões da aplicação
- **THEN** a subida falha

### Requirement: Chave de assinatura obrigatória
O backend SHALL falhar na subida quando a chave que assina os tokens de acesso estiver ausente ou for curta. A chave MUST NOT estar no repositório, e o ambiente local SHALL criar uma a cada subida.

#### Scenario: Sem chave
- **WHEN** o backend sobe sem a chave e fora do ambiente local
- **THEN** a subida falha com uma mensagem que aponta a configuração, sem mostrar o valor

#### Scenario: Troca da chave
- **WHEN** o backend volta com outra chave
- **THEN** os tokens de acesso antigos recebem 401, e a renovação continua funcionando

### Requirement: Armazenamento de imagens obrigatório
O backend SHALL exigir na subida o local onde as imagens ficam e o endereço público do site, usado nas imagens e nos links das lojas. O ambiente local SHALL trazer os dois prontos e preservar as imagens entre execuções.

#### Scenario: Subida sem a configuração
- **WHEN** o backend sobe fora do ambiente local sem um dos dois
- **THEN** a subida falha com uma mensagem que diz o que falta

#### Scenario: Reinício do ambiente local
- **WHEN** a pessoa para o ambiente e o sobe de novo
- **THEN** as imagens enviadas antes continuam disponíveis

### Requirement: Configuração do envio de e-mail
Fora do ambiente local, o backend MUST NOT subir sem o endereço do painel, o servidor de e-mail e o remetente, e SHALL enviar só por conexão cifrada. Uma falha do servidor de e-mail MUST NOT mudar a saúde do backend.

#### Scenario: Configuração ausente
- **WHEN** falta um dos três valores
- **THEN** a subida falha e diz qual variável preencher

#### Scenario: Servidor de e-mail sem cifra
- **WHEN** o servidor não aceita conexão cifrada fora do ambiente local
- **THEN** o e-mail não é enviado

#### Scenario: Servidor de e-mail fora do ar
- **WHEN** o servidor de e-mail não responde
- **THEN** o backend continua saudável e recebe pedidos
