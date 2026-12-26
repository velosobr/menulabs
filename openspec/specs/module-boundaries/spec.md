# module-boundaries Specification

## Purpose

Mantém as áreas do monorepo separadas, para que cada aplicação seja publicada sozinha, as licenças sejam respeitadas e o build possa ser dividido no futuro.

## Requirements

### Requirement: Dependências permitidas entre áreas
O build SHALL permitir dependências entre módulos somente dentro da mesma área ou de `backend`, `bff` e `app` para `shared` e `api-contract`.

#### Scenario: Uso do módulo compartilhado
- **WHEN** um módulo de `backend`, `bff` ou `app` depende de `shared` ou `api-contract`
- **THEN** a verificação passa

#### Scenario: BFF dependendo do backend
- **WHEN** um módulo do `bff` declara dependência de um módulo do `backend`
- **THEN** a verificação falha

#### Scenario: Código Apache dependendo de código AGPL
- **WHEN** um módulo de `app`, `shared` ou `api-contract` declara dependência de um módulo de `backend` ou `bff`
- **THEN** a verificação falha

### Requirement: Verificação sem adesão
A verificação SHALL valer para todo módulo do build Gradle, sem que ele precise ativá-la.

#### Scenario: Módulo novo
- **WHEN** um módulo é adicionado a uma área conhecida sem configuração extra
- **THEN** suas dependências são verificadas

#### Scenario: Área desconhecida
- **WHEN** um módulo é adicionado fora das áreas conhecidas
- **THEN** a verificação falha até a área ter regras definidas

### Requirement: Erro que orienta
A falha SHALL informar o módulo de origem, o de destino e as áreas permitidas.

#### Scenario: Mensagem de violação
- **WHEN** a verificação encontra uma dependência proibida
- **THEN** a mensagem cita os dois módulos e as áreas de que a origem pode depender

### Requirement: Verificação no fluxo padrão
A verificação SHALL rodar no comando padrão de build, na máquina de quem desenvolve e no CI.

#### Scenario: Build local
- **GIVEN** uma dependência proibida
- **WHEN** a pessoa roda o build padrão
- **THEN** o build falha
