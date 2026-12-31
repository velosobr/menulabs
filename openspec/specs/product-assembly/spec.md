# product-assembly Specification

## Purpose

Define como o cliente monta um produto no site da loja, escolhendo tamanho e opções e vendo o preço a cada escolha.

## Requirements

### Requirement: Preço a cada escolha
A página do produto SHALL mostrar o preço da escolha atual e atualizá-lo a cada mudança, segundo as regras de `product-pricing`.

#### Scenario: Página aberta
- **WHEN** o cliente abre a página do produto
- **THEN** um tamanho já está escolhido, e o preço dele aparece no HTML recebido

#### Scenario: Mais acompanhamentos que os inclusos
- **GIVEN** um grupo com 3 unidades inclusas
- **WHEN** o cliente escolhe quatro acompanhamentos
- **THEN** só o mais barato é cobrado

#### Scenario: Limite do grupo
- **WHEN** o cliente atinge o máximo do grupo
- **THEN** as outras opções ficam desligadas até ele retirar uma

#### Scenario: Página com escolha restaurada
- **WHEN** o navegador reabre a página com opções já marcadas
- **THEN** o preço corresponde a elas

#### Scenario: Produto que não existe
- **WHEN** a loja ou o produto não existe
- **THEN** a resposta é 404

### Requirement: Preço anunciado
A mudança de preço SHALL ser anunciada por leitores de tela, e toda escolha MUST poder ser feita com o teclado, com o foco visível.

#### Scenario: Escolha com o teclado
- **WHEN** o cliente marca uma opção usando só o teclado
- **THEN** o foco está visível na opção, e o novo preço é anunciado

### Requirement: Montagem sem JavaScript
Sem JavaScript, a página SHALL mostrar opções e preços, avisar que a montagem precisa dele e MUST NOT mostrar um total que não acompanha a escolha.

#### Scenario: Script bloqueado
- **WHEN** o cliente abre a página sem JavaScript
- **THEN** ele lê as opções com os preços e o aviso, e nenhum total aparece
