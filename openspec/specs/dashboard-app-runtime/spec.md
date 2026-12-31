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
O app publicado MUST NOT aceitar conexão sem TLS, fazer backup automático ou escrever no log. Nenhum app, publicado ou de desenvolvimento, SHALL escrever token ou senha no log.

#### Scenario: Escrita no log
- **WHEN** o código usa `println` ou o log do Android
- **THEN** o CI falha

#### Scenario: Sessão inteira
- **WHEN** a pessoa entra, renova e sai
- **THEN** nenhum token, senha ou e-mail aparece na saída do app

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

### Requirement: Ferramentas de desenvolvimento fora do app publicado
O app publicado MUST NOT ter o catálogo de componentes nem os dados de exemplo dele.

#### Scenario: App publicado
- **WHEN** o app é gerado para publicação
- **THEN** o catálogo não faz parte dele

### Requirement: Nenhuma loja no build
O app, publicado ou de desenvolvimento, MUST NOT ter uma loja definida. A loja vem da conta de quem entrou.

#### Scenario: App sem sessão
- **WHEN** a pessoa abre o app sem ter entrado
- **THEN** Entrar aparece, e nenhuma loja é aberta
