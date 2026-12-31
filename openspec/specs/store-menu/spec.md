# store-menu Specification

## Purpose

Permite que a loja monte e mantenha o próprio cardápio, com categorias, produtos e opções, e que o site e o pedido o consultem.

## Requirements

### Requirement: Categorias
A loja SHALL poder criar, renomear e apagar categorias. Uma nova MUST entrar no fim do cardápio, e uma com produtos MUST NOT ser apagada.

#### Scenario: Categoria nova
- **WHEN** a loja cria uma categoria
- **THEN** ela aparece vazia, depois das outras

#### Scenario: Categoria com produtos
- **WHEN** a loja apaga uma categoria que tem produtos
- **THEN** a resposta é 409, com `CATEGORY_NOT_EMPTY`, e nada muda

#### Scenario: Produto criado enquanto a categoria é apagada
- **WHEN** as duas operações chegam ao mesmo tempo
- **THEN** só uma é aceita, e nenhum produto fica sem categoria

### Requirement: Criação de produto
A loja SHALL poder criar um produto com nome, descrição, alergênicos, foto, preço ou tamanhos, e grupos de opções. Ele MUST entrar disponível, no fim da categoria.

#### Scenario: Produto completo
- **WHEN** a loja cria um produto com foto, alergênicos, tamanhos e grupos
- **THEN** a resposta traz tudo, com a versão 1 e o endereço da foto

#### Scenario: Categoria que não existe
- **WHEN** a categoria não existe ou é de outra loja
- **THEN** a resposta é 400, com `categoryId`, igual nos dois casos

### Requirement: Produto coerente
O sistema SHALL recusar um produto que não poderia ser vendido, dizendo os campos, e uma recusa MUST NOT mudar nada.

#### Scenario: Preço e tamanhos
- **WHEN** o produto tem preço e tamanhos, ou nenhum dos dois
- **THEN** a resposta é 400, com o campo

#### Scenario: Limites contraditórios
- **WHEN** um grupo tem mínimo ou inclusos acima do máximo, também depois do ajuste de um tamanho
- **THEN** a resposta é 400, com o grupo ou o tamanho

#### Scenario: Obrigatório impossível
- **WHEN** um grupo sem repetição exige mais opções do que tem
- **THEN** a resposta é 400, com o grupo

#### Scenario: Identificadores
- **WHEN** dois tamanhos, dois grupos ou duas opções do mesmo grupo têm o mesmo identificador, ou um tamanho ajusta um grupo que não existe
- **THEN** a resposta é 400, com o campo

### Requirement: Opções de cada produto
Os grupos e as opções SHALL ser de um só produto. Mudar o grupo de um produto MUST NOT mudar outro.

#### Scenario: Mesmo grupo em dois produtos
- **GIVEN** dois produtos com um grupo de mesmo nome e identificador
- **WHEN** a loja muda o preço de uma opção em um deles
- **THEN** o outro continua igual

### Requirement: Foto da própria loja
A foto SHALL ser uma imagem enviada para a mesma loja, e o uso dela SHALL ser declarado junto com a gravação do produto.

#### Scenario: Foto de outra loja
- **WHEN** a loja usa a foto de outra
- **THEN** a resposta é 400, com `product.imageId`, igual à de uma foto que não existe, e nada muda

#### Scenario: Foto trocada ou produto apagado
- **WHEN** a loja troca a foto ou apaga o produto
- **THEN** a foto antiga é removida depois de 24 horas, e as que estão em uso ficam

### Requirement: Edição sobre versão antiga recusada
Cada produto SHALL ter uma versão que cresce a cada mudança no que o editor envia, e uma edição SHALL informar a versão que a tela mostrava.

#### Scenario: Duas telas
- **WHEN** duas telas abertas na mesma versão salvam mudanças, em sequência ou ao mesmo tempo
- **THEN** a primeira é aceita, e a outra recebe 409, com `EDIT_CONFLICT`, sem mudar nada

#### Scenario: Produto de outra loja
- **WHEN** a dona de uma loja edita ou apaga o produto de outra
- **THEN** a resposta é 404, igual à de um produto que não existe

### Requirement: Esgotado com um toque
A loja SHALL poder marcar de 1 a 100 produtos, tamanhos ou opções como esgotados ou disponíveis em uma só operação, sem mudar a versão deles. Tudo MUST valer junto ou não valer.

#### Scenario: Edição aberta
- **GIVEN** um produto aberto no editor
- **WHEN** outra tela o marca como esgotado, e o editor salva
- **THEN** a edição é aceita, e o produto continua esgotado

#### Scenario: Mesma opção em vários produtos
- **WHEN** a loja esgota a mesma opção em três produtos
- **THEN** os três mudam juntos

#### Scenario: Opção nova na edição
- **WHEN** a edição acrescenta uma opção e mantém uma esgotada
- **THEN** a nova nasce disponível, e a outra continua esgotada

#### Scenario: Alvo que não existe mais
- **WHEN** um dos alvos não existe
- **THEN** a resposta é 404, e nenhum muda

### Requirement: Ordem do cardápio
A loja SHALL poder reordenar categorias e produtos e mover produtos entre categorias, enviando o cardápio inteiro. Um pedido de ordem que não tem exatamente as categorias e os produtos atuais MUST ser recusado.

#### Scenario: Produto movido
- **WHEN** a loja envia a ordem com um produto em outra categoria
- **THEN** o cardápio aparece na ordem enviada

#### Scenario: Produto criado ou apagado em outra tela
- **WHEN** a ordem foi montada antes de outra tela criar ou apagar um produto ou uma categoria
- **THEN** a resposta é 409, com `EDIT_CONFLICT`, e a ordem continua como estava

### Requirement: Produto apagado
A loja SHALL poder apagar um produto. Os pedidos já feitos MUST continuar com o nome e o preço da compra.

#### Scenario: Produto em um pedido
- **WHEN** a loja apaga um produto que está em um pedido
- **THEN** o pedido continua igual, e um pedido novo com ele é recusado com `PRODUCT_UNAVAILABLE`

### Requirement: Limites do cardápio
Uma loja SHALL ter até 50 categorias e 250 produtos, e um produto SHALL ter até 200 opções somando os grupos, também com criações simultâneas.

#### Scenario: Limite atingido
- **WHEN** a loja no limite cria outra categoria ou outro produto
- **THEN** a resposta é 422, com `MENU_LIMIT_REACHED`, e nada é criado

### Requirement: Consulta do cardápio
Quem trabalha na loja e qualquer cliente SHALL ver o cardápio na ordem da loja, com o que está esgotado marcado. A resposta MUST trazer um cardápio que existiu de fato, mesmo durante uma edição.

#### Scenario: Cardápio público
- **WHEN** alguém sem sessão consulta o cardápio de uma loja
- **THEN** recebe categorias e produtos na ordem, com fotos, alergênicos e esgotados

#### Scenario: Loja que não existe
- **WHEN** alguém consulta o cardápio de uma loja que não existe
- **THEN** a resposta é 404

#### Scenario: Outra loja
- **WHEN** duas lojas têm cardápio
- **THEN** cada consulta traz só o da loja pedida
