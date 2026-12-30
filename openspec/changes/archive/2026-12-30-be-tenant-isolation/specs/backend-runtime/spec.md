# Spec Delta

## ADDED Requirements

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
