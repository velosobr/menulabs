# link-preview Specification

## Purpose

Define o que aparece quando o link de uma loja é enviado no WhatsApp ou em outro aplicativo que mostra prévia.

## Requirements

### Requirement: Nome e logo na prévia
O HTML da página da loja SHALL trazer, sem depender de JavaScript, os metadados da prévia com o nome, o endereço público e o logo da loja.

#### Scenario: Loja com logo
- **WHEN** um aplicativo lê o link de uma loja com logo
- **THEN** ele recebe o nome da loja, uma frase que convida a pedir, o endereço público e o logo, com endereço completo e medidas

#### Scenario: Logo em vários tamanhos
- **WHEN** o logo tem mais de um tamanho
- **THEN** a prévia usa o menor com pelo menos 300 px de largura, ou o maior que existir

#### Scenario: Nome com HTML malicioso
- **WHEN** o nome da loja contém uma marcação
- **THEN** ela aparece como texto

### Requirement: Prévia sem logo
A falta de uma imagem MUST NOT impedir a prévia nem trazer a marca da MenuLabs.

#### Scenario: Sem logo, com capa
- **WHEN** a loja só tem a foto de capa
- **THEN** a prévia usa a capa

#### Scenario: Sem logo e sem capa
- **WHEN** a loja não tem imagem
- **THEN** a prévia mostra nome e frase, sem imagem

### Requirement: Prévia que não envelhece
A prévia SHALL trazer só informação que não muda ao longo do dia, porque os aplicativos a guardam.

#### Scenario: Loja fechada
- **WHEN** o link é enviado com a loja fechada
- **THEN** a prévia é igual à da loja aberta

### Requirement: Páginas sem prévia de loja
Uma página de erro MUST NOT trazer metadados de loja.

#### Scenario: Loja não encontrada
- **WHEN** o link não corresponde a uma loja
- **THEN** a resposta não tem metadados de prévia
