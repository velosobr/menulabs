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
Cada combinação prevista de texto e fundo SHALL ter contraste de pelo menos 4,5:1, e cada componente ou foco, de pelo menos 3:1, nos dois temas.

#### Scenario: Cor com contraste insuficiente
- **WHEN** uma cor de texto muda para um valor com contraste menor que 4,5:1 em um dos seus fundos, no claro ou no escuro
- **THEN** o CI falha e aponta o tema e a combinação

### Requirement: Privacidade e peso das fontes
As interfaces SHALL usar as fontes guardadas no repositório, servidas pelo próprio produto, e MUST NOT chamar terceiros. Os arquivos baixados pelo navegador SHALL somar no máximo 60 KB, e o texto MUST aparecer com a fonte do sistema enquanto eles não chegam. O app SHALL levar as mesmas fontes dentro dele.

#### Scenario: Abertura do site
- **WHEN** o cliente abre o site da loja
- **THEN** as fontes vêm do mesmo endereço do site, e nenhum terceiro é chamado

#### Scenario: Fonte que não chega
- **WHEN** o arquivo da fonte demora ou falha
- **THEN** o texto continua legível com a fonte do sistema

#### Scenario: Fonte pesada demais
- **WHEN** os arquivos do navegador passam de 60 KB somados
- **THEN** o CI falha

#### Scenario: App sem internet
- **WHEN** o app abre sem internet
- **THEN** as letras são as da marca

### Requirement: Tema escuro
Os valores visuais SHALL ter um conjunto de cores escuras com os mesmos nomes do claro, aplicado somente às interfaces que seguem o tema do sistema.

#### Scenario: Painel com o sistema no escuro
- **WHEN** o painel segue o tema do sistema e o sistema está no escuro
- **THEN** o painel usa as cores escuras

#### Scenario: Site com o sistema no escuro
- **WHEN** o cliente abre o site da loja com o sistema no escuro
- **THEN** o site continua com as cores claras

#### Scenario: Cor sem par
- **WHEN** uma cor existe em um tema e falta no outro
- **THEN** o CI falha
