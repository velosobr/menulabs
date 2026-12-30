# dashboard-app-design-system Specification

## Purpose

Define os componentes, os layouts e os textos comuns do app do painel, para que toda tela tenha a aparência aprovada e possa ser usada por qualquer pessoa.

## Requirements

### Requirement: Aparência do design aprovado
Os componentes SHALL usar as letras, as cores e as medidas do design aprovado, nos temas claro e escuro.

#### Scenario: Letras da marca
- **WHEN** o app abre em Android ou desktop, sem internet
- **THEN** títulos e textos aparecem com as letras da marca

#### Scenario: Aviso de erro
- **WHEN** um aviso de erro aparece no tema claro ou no escuro
- **THEN** o texto e o fundo são os do design

### Requirement: Contraste dos componentes
Todo texto de um componente ativo SHALL ter contraste de pelo menos 4,5:1 com o fundo em que aparece, nos dois temas.

#### Scenario: Texto claro demais
- **WHEN** um componente do catálogo usa uma cor de texto com contraste menor que 4,5:1
- **THEN** o CI falha e aponta o texto e o tema

### Requirement: Área de toque
Tudo o que pode ser tocado SHALL ocupar pelo menos 48 por 48 dp.

#### Scenario: Botão pequeno
- **WHEN** um componente do catálogo ocupa menos que isso
- **THEN** o CI falha e aponta o componente

### Requirement: Fonte ampliada
Com a fonte do aparelho em 200%, nenhum texto de um componente SHALL ser cortado ou coberto em um celular de 360 dp de largura.

#### Scenario: Componente de altura fixa
- **WHEN** um componente do catálogo corta o próprio texto com a fonte em 200%
- **THEN** o CI falha e aponta o texto

#### Scenario: Computador com a fonte ampliada
- **WHEN** a fonte ampliada deixa pouco espaço para dois painéis
- **THEN** a tela passa a mostrar um painel só

### Requirement: Leitor de tela
Cada componente SHALL informar ao leitor de tela o seu papel, o seu nome e o seu estado.

#### Scenario: Opção escolhida
- **WHEN** a pessoa chega a uma opção já escolhida
- **THEN** o leitor diz o nome, que é uma opção e que está escolhida

#### Scenario: Campo com erro
- **WHEN** um campo tem um erro
- **THEN** o leitor diz o erro junto com o campo

#### Scenario: Envio em andamento
- **WHEN** um botão está enviando
- **THEN** ele continua com o mesmo nome, informa que está carregando e não aceita outro toque

### Requirement: Layout pela largura
O layout SHALL depender do espaço disponível, e não do tipo de aparelho.

#### Scenario: Janela estreita
- **WHEN** a janela do desktop fica da largura de um celular
- **THEN** o menu vai para baixo, e a tela mostra um painel por vez

#### Scenario: Janela larga
- **WHEN** há espaço para a lista e o detalhe
- **THEN** os dois aparecem lado a lado, com o menu à esquerda

#### Scenario: Tela que muda de tamanho
- **WHEN** a pessoa muda o tamanho da janela com um pedido aberto
- **THEN** o mesmo pedido continua aberto

### Requirement: Textos traduzíveis
Todo texto do app SHALL ficar no arquivo de textos do idioma, inclusive o que só o leitor de tela diz. O app MUST usar o português quando não tem o idioma do aparelho.

#### Scenario: Texto escrito no código
- **WHEN** uma tela ou um componente tem um texto escrito direto no código
- **THEN** o CI falha e aponta o arquivo e a linha

#### Scenario: Tradução incompleta
- **WHEN** um idioma não tem um texto que existe em português, ou tem valores diferentes dentro dele
- **THEN** o CI falha e aponta o texto

### Requirement: Catálogo de componentes
O app de desenvolvimento SHALL ter um catálogo com todos os componentes comuns, em Android e desktop. Nele, a pessoa MUST poder trocar o tema e o tamanho da fonte.

#### Scenario: Componente fora do catálogo
- **WHEN** um componente comum não aparece no catálogo
- **THEN** o CI falha e aponta o componente
