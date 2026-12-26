# design-tokens Specification

## Purpose

Define os valores visuais comuns ao site, ao app e ao painel web, para que os três tenham a mesma aparência e continuem legíveis.

## Requirements

### Requirement: Fonte única
Os valores visuais comuns SHALL ser definidos em um único arquivo, e os arquivos derivados MUST corresponder a ele.

#### Scenario: Arquivo derivado desatualizado
- **WHEN** um valor muda na fonte e o arquivo derivado não é gerado de novo
- **THEN** o CI falha e aponta o arquivo

#### Scenario: Token inválido
- **WHEN** a fonte tem um token de tipo desconhecido ou com valor malformado
- **THEN** a geração falha e aponta o token

### Requirement: Contraste dos tokens
Cada combinação prevista de texto e fundo SHALL ter contraste de pelo menos 4,5:1, e cada componente ou foco, de pelo menos 3:1.

#### Scenario: Cor com contraste insuficiente
- **WHEN** uma cor de texto muda para um valor com contraste menor que 4,5:1 em um dos seus fundos
- **THEN** o CI falha e aponta a combinação

### Requirement: Privacidade e peso das fontes
As interfaces SHALL usar a fonte do sistema, sem baixar arquivos de fonte e sem chamar terceiros.

#### Scenario: Abertura do site
- **WHEN** o cliente abre o site da loja
- **THEN** nenhuma fonte é baixada
