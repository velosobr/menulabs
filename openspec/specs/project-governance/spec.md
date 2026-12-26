# project-governance Specification

## Purpose

Deixa claro, para quem encontra o projeto, o que as licenças permitem, como contribuir e como relatar uma falha de segurança.

## Requirements

### Requirement: Licença identificável por área
O repositório SHALL informar a licença de cada área: AGPL-3.0 para backend, BFF, site e painel web; Apache-2.0 para app, módulo compartilhado e contrato da API.

#### Scenario: Consulta da licença
- **WHEN** alguém quer reutilizar o código de uma área
- **THEN** encontra, a partir do README, a licença dela e o texto completo

#### Scenario: Arquivo fora das áreas
- **WHEN** um arquivo não pertence a nenhuma área listada nem declara licença própria
- **THEN** o documento de licenças indica qual se aplica

### Requirement: Contribuições de código ainda fechadas
O repositório SHALL informar que aceita issues, mas ainda não aceita pull requests externos.

#### Scenario: Pessoa interessada em contribuir
- **WHEN** alguém lê o guia de contribuição
- **THEN** sabe que pode abrir issues e que pull requests externos ainda não são aceitos

### Requirement: Canal privado para vulnerabilidades
O projeto SHALL oferecer um canal privado para relatar vulnerabilidades, documentado em `SECURITY.md`, sem expor e-mail pessoal.

#### Scenario: Relato de falha
- **WHEN** uma pessoa segue as instruções do `SECURITY.md`
- **THEN** envia um relato visível só para ela e para os mantenedores

### Requirement: README em inglês
O README principal SHALL estar em inglês e explicar o que é o projeto, seu estado atual, como subir o ambiente, como ativar o hook e onde estão licenças e decisões.

#### Scenario: Primeiro contato
- **WHEN** alguém abre o repositório pela primeira vez
- **THEN** consegue subir o ambiente local seguindo apenas o README
