# dashboard-web-design-system Specification

## Purpose

Define os componentes, a navegação e os textos comuns do painel web, para que toda tela tenha a aparência aprovada e possa ser usada por qualquer pessoa, no celular e no computador.

## Requirements

### Requirement: Aparência do design aprovado
Os componentes SHALL usar as letras, as cores e as medidas do design aprovado, e o painel SHALL seguir o tema claro ou escuro do sistema.

#### Scenario: Sistema no escuro
- **WHEN** a pessoa abre o painel com o sistema no escuro
- **THEN** o painel aparece com as cores escuras do design

### Requirement: Contraste dos componentes
Todo texto de um componente ativo SHALL ter contraste de pelo menos 4,5:1 com o fundo em que aparece, nos dois temas.

#### Scenario: Texto claro demais
- **WHEN** um componente do catálogo tem um texto com contraste menor que 4,5:1
- **THEN** o CI falha e aponta o texto e o tema

### Requirement: Nome, papel e estado
Cada componente SHALL informar ao leitor de tela o seu nome, o seu papel e o seu estado.

#### Scenario: Campo sem nome
- **WHEN** um campo do catálogo não tem nome
- **THEN** o CI falha e aponta o campo

#### Scenario: Campo com erro
- **WHEN** um campo tem um erro
- **THEN** o leitor diz o erro junto com o campo

#### Scenario: Envio em andamento
- **WHEN** um botão está enviando
- **THEN** ele mantém o nome e o foco, informa que está ocupado e não aceita outro clique

### Requirement: Uso pelo teclado
Tudo o que aceita clique SHALL ser alcançado pelo teclado, com o foco visível, e a pessoa MUST conseguir sair de qualquer componente.

#### Scenario: Foco invisível
- **WHEN** um componente do catálogo recebe o foco sem um contorno de contraste 3:1, ou com o contorno cortado ou coberto
- **THEN** o CI falha e aponta o componente

#### Scenario: Foco preso
- **WHEN** a tecla Tab não consegue sair de um componente do catálogo
- **THEN** o CI falha e aponta o componente

#### Scenario: Diálogo
- **WHEN** um diálogo ou uma folha abre
- **THEN** o foco entra nele, o resto da página fica inacessível, Esc fecha, e o foco volta para o botão que abriu

#### Scenario: Formulário com erros
- **WHEN** a pessoa envia um formulário com campos errados
- **THEN** o foco vai para o primeiro campo com erro

### Requirement: Celular e fonte ampliada
Nenhum componente SHALL deixar a página mais larga que a tela ou cortar um texto, em uma tela de 320 px ou em uma de 390 px com a letra em 200%. Tudo o que pode ser tocado SHALL ocupar pelo menos 44 por 44 px.

#### Scenario: Página mais larga que o celular
- **WHEN** um componente do catálogo passa da largura da tela
- **THEN** o CI falha e aponta o que passou

#### Scenario: Texto cortado
- **WHEN** um componente de altura fixa corta o próprio texto com a letra em 200%
- **THEN** o CI falha e aponta o texto

#### Scenario: Botão pequeno
- **WHEN** um componente do catálogo ocupa menos que 44 por 44 px
- **THEN** o CI falha e aponta o componente

### Requirement: Navegação pela largura
A navegação SHALL ter as abas Pedidos, Cardápio, Histórico e Loja, embaixo em telas estreitas e ao lado nas largas. Uma tela aberta a partir de uma aba SHALL mostrar como voltar.

#### Scenario: Celular
- **WHEN** a pessoa abre uma aba no celular
- **THEN** as quatro abas ficam embaixo, e a atual está marcada

#### Scenario: Tela interna no celular
- **WHEN** a pessoa abre uma tela de dentro de uma aba no celular
- **THEN** as abas dão lugar à ação da tela, e o topo mostra Voltar

#### Scenario: Computador
- **WHEN** a janela é larga
- **THEN** as abas ficam à esquerda em todas as telas, e a lista e o detalhe aparecem lado a lado

### Requirement: Textos traduzíveis
Todo texto do painel SHALL ficar nos textos do idioma, inclusive o que só o leitor de tela diz. O painel MUST usar o português quando não tem o idioma do navegador.

#### Scenario: Texto escrito no código
- **WHEN** uma tela ou um componente tem um texto escrito direto no código
- **THEN** o CI falha e aponta o arquivo e a linha

#### Scenario: Tradução incompleta
- **WHEN** um idioma não tem um texto que existe em português, ou pede valores diferentes
- **THEN** o CI falha e aponta o texto

### Requirement: Catálogo de componentes
O projeto SHALL ter um catálogo com todos os componentes comuns do painel web, que abre sem backend.

#### Scenario: Componente fora do catálogo
- **WHEN** um componente comum não aparece no catálogo
- **THEN** o CI falha e aponta o componente
