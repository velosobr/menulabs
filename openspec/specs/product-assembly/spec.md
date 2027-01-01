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

#### Scenario: Escolha incompleta
- **WHEN** falta uma escolha obrigatória
- **THEN** o preço é o do que já foi escolhido, e não aparece enquanto for zero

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

### Requirement: Página para todo produto
Cada produto do cardápio SHALL ter uma página de montagem, aberta pelo botão de escolher.

#### Scenario: Escolha no cardápio
- **WHEN** o cliente toca no botão de escolher de um produto
- **THEN** a página desse produto abre, com o nome e a descrição

#### Scenario: Produto sem opções
- **WHEN** o produto não tem tamanhos nem grupos
- **THEN** a página traz foto, observação, quantidade e preço, e o item pode ser adicionado

### Requirement: Foto e alergênicos do produto
A página do produto SHALL mostrar a foto e o texto de alergênicos informados pela loja.

#### Scenario: Produto completo
- **WHEN** a loja informou foto e alergênicos
- **THEN** a página mostra os dois, com o texto inteiro, como foi escrito

#### Scenario: Produto sem foto ou sem alergênicos
- **WHEN** a loja não informou um deles
- **THEN** a página não deixa espaço vazio e não afirma que o produto é livre de alergênicos

#### Scenario: Foto que não carregou
- **WHEN** a foto falha
- **THEN** o espaço continua igual, sem ícone de imagem quebrada

### Requirement: Tamanho inicial
A página SHALL abrir com o primeiro tamanho que pode ser pedido, na ordem da loja.

#### Scenario: Primeiro tamanho esgotado
- **WHEN** o primeiro tamanho esgotou e o segundo não
- **THEN** o segundo está escolhido, e o primeiro aparece como "Esgotado"

#### Scenario: Tamanho que não pode ser completado
- **WHEN** um tamanho exige mais opções do que as disponíveis
- **THEN** ele aparece como "Esgotado"

### Requirement: Limites do tamanho escolhido
A regra, o contador e o limite de cada grupo SHALL ser os do tamanho escolhido. Trocar de tamanho MUST NOT desmarcar nenhuma opção.

#### Scenario: Tamanho com outro máximo
- **WHEN** o cliente troca de um tamanho que aceita 4 para um que aceita 10
- **THEN** a regra, o contador e o limite passam a ser os de 10

#### Scenario: Escolhas acima do novo limite
- **GIVEN** seis opções escolhidas
- **WHEN** o cliente troca para um tamanho que aceita 4
- **THEN** as seis continuam escolhidas, e o grupo diz que o tamanho aceita até 4 e que faltam retirar 2
- **AND** o item não pode ser adicionado até ele retirar duas

### Requirement: Escolha obrigatória
Um grupo com mínimo SHALL aparecer como obrigatório. Ao adicionar sem cumprir o mínimo, a página MUST levar o cliente ao primeiro grupo incompleto e dizer o que falta.

#### Scenario: Obrigatório pulado
- **WHEN** o cliente toca em "Adicionar" sem a escolha obrigatória
- **THEN** o foco vai para o grupo, com o erro junto dele, e nenhum item é entregue

#### Scenario: Erro resolvido
- **WHEN** o cliente completa o grupo
- **THEN** o erro some

### Requirement: Opção repetida
Em um grupo que permite repetição, o cliente SHALL poder escolher a quantidade de cada opção até o máximo do grupo.

#### Scenario: Três porções iguais
- **GIVEN** um grupo com 1 unidade inclusa e opções de R$ 2,00
- **WHEN** o cliente escolhe três porções da mesma opção
- **THEN** duas são cobradas, e o contador mostra 3

#### Scenario: Máximo atingido
- **WHEN** a soma das quantidades chega ao máximo do grupo
- **THEN** nenhuma quantidade do grupo pode aumentar

### Requirement: Esgotado na montagem
Tamanho e opção esgotados SHALL aparecer com a marca "Esgotado" e MUST NOT poder ser escolhidos. Um produto esgotado MUST NOT poder ser adicionado.

#### Scenario: Opção esgotada
- **WHEN** a loja marcou uma opção como esgotada
- **THEN** ela aparece com a marca, sem controle para escolher

#### Scenario: Página de um produto esgotado
- **WHEN** o cliente abre a página de um produto esgotado
- **THEN** ela diz que ele acabou, oferece o cardápio, e o botão de adicionar fica desligado

### Requirement: Observação e quantidade
O cliente SHALL poder escrever uma observação de até 200 caracteres e escolher de 1 a 50 unidades. O preço do botão MUST ser o das unidades escolhidas.

#### Scenario: Mais de uma unidade
- **WHEN** o cliente escolhe duas unidades de um produto montado por R$ 22,00
- **THEN** o botão mostra R$ 44,00

#### Scenario: Observação
- **WHEN** o cliente escreve uma observação
- **THEN** o contador acompanha os caracteres, e a página não aceita mais de 200

### Requirement: Item pronto para o carrinho
Ao adicionar uma escolha válida, a página SHALL guardar no carrinho um item no formato do pedido do contrato, com o preço unitário visto pelo cliente, e abrir o carrinho. Uma escolha inválida MUST NOT gerar item.

#### Scenario: Escolha válida
- **WHEN** o cliente toca em "Adicionar" com a escolha completa
- **THEN** um item é entregue, com produto, tamanho, opções, quantidade e observação
- **AND** o carrinho abre com ele

#### Scenario: Mesmo preço do servidor
- **WHEN** a página recebe cada escolha da tabela de exemplos do domínio
- **THEN** o preço é o da tabela, e as escolhas recusadas por ela não geram item

#### Scenario: Navegador que não guarda
- **WHEN** o navegador impede guardar o item
- **THEN** a página diz isso, e as escolhas continuam à vista

### Requirement: Mudança durante a montagem
Com a página visível, uma mudança na loja ou no produto SHALL aparecer em até 60 segundos, e logo ao voltar para ela depois de 30 segundos ou mais. O cliente MUST NOT perder nenhuma escolha sem aviso.

#### Scenario: Opção escolhida esgota
- **WHEN** uma opção escolhida esgota
- **THEN** só ela sai da escolha, um aviso diz o nome dela, e o preço acompanha

#### Scenario: Tamanho escolhido esgota
- **WHEN** o tamanho escolhido esgota
- **THEN** o aviso diz o nome dele, as outras escolhas ficam, e a página pede outro tamanho

#### Scenario: Produto esgota
- **WHEN** o produto esgota
- **THEN** a página diz que ele acabou, e o botão de adicionar desliga
- **AND** as escolhas continuam à vista e voltam a valer se ele ficar disponível

#### Scenario: Loja fecha
- **WHEN** a loja fecha ou pausa
- **THEN** a página diz quando o envio volta, e a montagem continua

#### Scenario: Nada escolhido mudou
- **WHEN** a releitura traz só mudanças que não afetam a escolha
- **THEN** escolhas, observação, quantidade, foco e posição na página continuam iguais

### Requirement: Edição de um item do carrinho
Aberta a partir de um item do carrinho, a página SHALL trazer as escolhas, a quantidade e a observação dele, e o botão MUST ser "Salvar".

#### Scenario: Item aberto para edição
- **WHEN** o cliente toca em "Editar" no carrinho
- **THEN** a página do produto abre com o que ele tinha escolhido, e o preço corresponde

#### Scenario: Parte da escolha acabou
- **WHEN** uma opção do item não existe mais ou esgotou
- **THEN** a página diz o nome dela e traz o resto

#### Scenario: Item que não existe mais
- **WHEN** o item foi removido antes da edição
- **THEN** a página abre como a de um item novo
