# dashboard-app-runtime Specification

## Purpose

Define a base do app do painel: plataformas, uso do contrato, falhas, segurança e build.

## Requirements

### Requirement: Plataformas
O app SHALL rodar em Android 8 ou mais novo e em desktop, e SHALL compilar para iOS no CI.

#### Scenario: Código que não serve ao iOS
- **WHEN** o código comum usa algo que só existe na JVM
- **THEN** o CI falha

### Requirement: Tolerância a novidades
O app instalado SHALL continuar funcionando quando a API ganha um campo ou um valor de enum.

#### Scenario: Papel desconhecido
- **WHEN** a resposta traz um campo e um papel que o app não conhece
- **THEN** a tela abre sem mostrar o papel

### Requirement: Escrita enviada uma vez
O app MUST NOT repetir sozinho uma chamada que altera dados.

#### Scenario: Conexão interrompida
- **WHEN** a conexão cai durante um envio
- **THEN** o servidor recebe um envio só, e a pessoa vê a falha

### Requirement: Falha explicada
Toda falha SHALL ser mostrada em português, com um modo de tentar de novo e sem código técnico.

#### Scenario: Versão sem suporte
- **WHEN** a API responde que a versão não é mais aceita
- **THEN** o app pede a atualização

### Requirement: Versão identificada
Toda chamada SHALL informar a plataforma e a versão do app.

#### Scenario: Chamada à API
- **WHEN** o app chama a API
- **THEN** a chamada leva `Client-Version`

### Requirement: Dados protegidos no aparelho
O app publicado MUST NOT aceitar conexão sem TLS, fazer backup automático ou escrever no log.

#### Scenario: Escrita no log
- **WHEN** o código usa `println`
- **THEN** o CI falha

### Requirement: Build sem o SDK do Android
Backend, BFF e código compartilhado SHALL ser compilados em uma máquina sem o SDK do Android.

#### Scenario: Máquina sem SDK
- **WHEN** alguém roda o build sem SDK do Android
- **THEN** o build avisa que o app ficou de fora e continua

### Requirement: Tema do sistema
O app SHALL seguir o tema claro ou escuro do sistema, com as cores do design aprovado.

#### Scenario: Sistema no escuro
- **WHEN** o sistema está no tema escuro
- **THEN** o app abre com as cores escuras

### Requirement: Loja antes do login
Enquanto não há login, só o app de desenvolvimento SHALL abrir direto a fila de uma loja, definida na configuração do build. O app publicado MUST NOT ter uma loja definida.

#### Scenario: App de desenvolvimento
- **WHEN** a pessoa abre o app de desenvolvimento
- **THEN** a fila da loja configurada aparece

#### Scenario: App publicado
- **WHEN** a pessoa abre o app publicado
- **THEN** nenhuma loja é aberta sozinha

### Requirement: Ferramentas de desenvolvimento fora do app publicado
O app publicado MUST NOT ter o catálogo de componentes nem os dados de exemplo dele.

#### Scenario: App publicado
- **WHEN** o app é gerado para publicação
- **THEN** o catálogo não faz parte dele
