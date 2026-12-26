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
