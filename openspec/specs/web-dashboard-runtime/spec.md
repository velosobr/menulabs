# web-dashboard-runtime Specification

## Purpose

Define a base do painel web: como ele usa o contrato, trata falhas e é verificado antes da publicação.

## Requirements

### Requirement: Tipos vindos do contrato
O painel SHALL gerar tipos e validação a partir do contrato a cada build.

#### Scenario: Campo renomeado
- **WHEN** o contrato renomeia um campo que uma tela usa
- **THEN** o build falha

### Requirement: Tolerância a novidades
O painel publicado SHALL continuar funcionando quando a API ganha um campo ou um valor de enum.

#### Scenario: Valor desconhecido
- **WHEN** a resposta traz um valor de enum que o painel não conhece
- **THEN** a tela abre sem mostrar esse valor

### Requirement: Falha explicada
Toda falha SHALL ser mostrada em português, com um modo de tentar de novo e sem código técnico.

#### Scenario: Serviço fora do ar
- **WHEN** a API responde 503 com um tempo de espera
- **THEN** o painel tenta de novo uma vez, depois desse tempo, e então explica a falha

#### Scenario: Sem internet
- **WHEN** não há conexão
- **THEN** o painel explica a falha, em vez de esperar sem fim

### Requirement: Simulação fora da produção
A API simulada MUST NOT fazer parte do build publicado.

#### Scenario: Simulação incluída por engano
- **WHEN** o build contém código ou dados da simulação
- **THEN** o CI falha

### Requirement: Página publicada segura e acessível
O build publicado SHALL funcionar sob uma política que só permite conteúdo da própria origem, sem falhas automáticas de acessibilidade, em telas de 390 e 1280 px.

#### Scenario: Script inline
- **WHEN** a página ganha um script inline
- **THEN** o CI falha

### Requirement: Fronteiras entre funcionalidades
Uma funcionalidade do painel MUST NOT depender de outra.

#### Scenario: Importação entre funcionalidades
- **WHEN** uma funcionalidade importa um arquivo de outra
- **THEN** o CI falha

### Requirement: Nada pessoal no navegador
O painel MUST NOT gravar dados pessoais nem tokens no armazenamento do navegador ou no console.

#### Scenario: Uso de armazenamento
- **WHEN** o código usa `localStorage`
- **THEN** o CI falha

### Requirement: Catálogo fora da produção
O painel publicado MUST NOT ter o catálogo de componentes, os exemplos dele nem os estilos que só ele usa.

#### Scenario: Catálogo incluído por engano
- **WHEN** o build publicado contém uma parte do catálogo
- **THEN** o CI falha
