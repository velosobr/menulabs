# storefront-cart Specification

## Purpose

Define como o cliente guarda, confere e corrige os itens que escolheu em uma loja, até o pedido ficar pronto para o envio.

## Requirements

### Requirement: Carrinho guardado no aparelho
O carrinho SHALL continuar no aparelho do cliente por 7 dias desde a última mudança, sem conta, e cada loja MUST ter o seu.

#### Scenario: Página recarregada
- **WHEN** o cliente recarrega o carrinho, ou fecha a página e volta
- **THEN** os mesmos itens aparecem, com as mesmas quantidades

#### Scenario: Duas lojas
- **WHEN** o cliente tem itens em uma loja e abre o carrinho de outra
- **THEN** nenhum item da primeira aparece na segunda, e o da primeira continua guardado

#### Scenario: Duas abas
- **WHEN** o cliente acrescenta um item em cada aba da mesma loja
- **THEN** os dois ficam no carrinho, e as duas abas o mostram

#### Scenario: Carrinho antigo
- **WHEN** passam mais de 7 dias sem mudança
- **THEN** o carrinho está vazio

#### Scenario: Conteúdo guardado inválido
- **WHEN** o que está guardado não pode ser lido
- **THEN** o carrinho aparece vazio, e a página funciona

### Requirement: Observação só na aba
A observação do item SHALL ficar só na aba em que foi escrita. O cliente MUST ser avisado quando ela não estiver mais guardada.

#### Scenario: Mesma aba
- **WHEN** o cliente recarrega o carrinho na mesma aba
- **THEN** a observação continua no item

#### Scenario: Outra aba ou aba fechada
- **WHEN** o cliente abre o carrinho em outra aba
- **THEN** o item diz que a observação não ficou guardada e pode ser editado

#### Scenario: Sem vazamento
- **WHEN** o cliente usa o carrinho com uma observação
- **THEN** ela não aparece em endereço, console, pedido à rede nem no armazenamento que sobrevive à aba

### Requirement: Itens do carrinho
A página SHALL mostrar, para cada item, foto, nome, escolhas, observação, quantidade e valor, com nome, foto e preço atuais do cardápio.

#### Scenario: Carrinho com itens
- **WHEN** o carrinho tem itens
- **THEN** cada um aparece com as escolhas e o valor da linha, e a página mostra subtotal, entrega e total

#### Scenario: Carrinho vazio
- **WHEN** não há itens
- **THEN** a página diz que o pedido começa no cardápio e leva até ele, sem total

#### Scenario: Item igual a outro
- **WHEN** o cliente adiciona um item com o mesmo produto, tamanho, opções e observação
- **THEN** a quantidade da linha aumenta, sem uma linha nova

#### Scenario: Observações diferentes
- **WHEN** só a observação é diferente
- **THEN** são duas linhas

#### Scenario: Soma acima do limite
- **WHEN** a soma passaria de 50 unidades
- **THEN** nenhuma linha passa de 50, e nenhuma unidade se perde

### Requirement: Quantidade e total
O cliente SHALL poder mudar a quantidade de 1 a 50, e o total MUST acompanhar com o valor que o servidor calcularia.

#### Scenario: Mais uma unidade
- **WHEN** o cliente aumenta a quantidade
- **THEN** o valor da linha, o subtotal e o total mudam, e o foco continua no controle

#### Scenario: Taxa por bairro
- **WHEN** a taxa muda com o bairro
- **THEN** a entrega e o total aparecem como "a partir de", com a menor taxa

#### Scenario: Só retirada
- **WHEN** a loja não entrega
- **THEN** a página mostra a retirada grátis, e o total é o subtotal

### Requirement: Remover e desfazer
Remover um item SHALL valer na hora, sem confirmação, e o cliente MUST poder desfazer.

#### Scenario: Desfazer
- **WHEN** o cliente remove um item e toca em "Desfazer"
- **THEN** o item volta à mesma posição, com quantidade, escolhas e observação

#### Scenario: Último item
- **WHEN** o cliente remove o único item
- **THEN** o carrinho fica vazio, e "Desfazer" continua disponível

### Requirement: Editar um item
O cliente SHALL poder abrir um item, mudar as escolhas e salvar, e a mudança MUST valer para a mesma linha.

#### Scenario: Escolha trocada
- **WHEN** o cliente edita um item e salva
- **THEN** a linha mostra a nova escolha, na mesma posição, e o carrinho não ganha outra linha

#### Scenario: Edição abandonada
- **WHEN** o cliente volta sem salvar
- **THEN** o item continua como estava

#### Scenario: Edição que iguala dois itens
- **WHEN** o item editado fica igual a outro
- **THEN** os dois viram uma linha, com as quantidades somadas

### Requirement: Pedido mínimo no carrinho
Abaixo do pedido mínimo, a página SHALL dizer quanto falta. O pedido MUST NOT continuar quando a loja só entrega.

#### Scenario: Loja com retirada
- **WHEN** o subtotal é menor que o mínimo e a loja oferece retirada
- **THEN** a página diz quanto falta para a entrega e que a retirada não tem mínimo, e o cliente pode continuar

#### Scenario: Loja que só entrega
- **WHEN** o subtotal é menor que o mínimo e a loja não oferece retirada
- **THEN** a página diz quanto falta, e o cliente não pode continuar

#### Scenario: Igual ao mínimo
- **WHEN** o subtotal é igual ao mínimo
- **THEN** não há aviso, e o cliente pode continuar

### Requirement: Item que não pode mais ser pedido
Um item que esgotou, sumiu do cardápio ou perdeu parte da escolha SHALL continuar à vista, marcado, fora do total, e MUST NOT ir para o checkout.

#### Scenario: Produto esgotado
- **WHEN** um produto do carrinho esgota
- **THEN** o item diz que acabou, um aviso diz o nome dele, e o total muda

#### Scenario: Produto apagado
- **WHEN** a loja apaga o produto
- **THEN** o item aparece como esgotado, com o nome que tinha

#### Scenario: Opção esgotada
- **WHEN** uma opção ou o tamanho escolhido acaba
- **THEN** o item diz que a escolha não vale mais e pode ser editado

#### Scenario: Produto volta
- **WHEN** o produto fica disponível de novo
- **THEN** o item volta a contar no total

#### Scenario: Nada pode ser pedido
- **WHEN** todos os itens acabaram
- **THEN** o cliente não pode continuar

### Requirement: Preço que mudou
Quando o preço de um item é diferente do que o cliente viu, a página SHALL usar o novo, mostrar o antigo e avisar. O aviso MUST ficar até o cliente continuar ou editar o item.

#### Scenario: Preço subiu ou desceu
- **WHEN** a loja muda o preço de um item do carrinho
- **THEN** o item mostra o valor novo e o anterior, e o aviso diz a diferença

#### Scenario: Página recarregada
- **WHEN** o cliente recarrega sem continuar
- **THEN** o aviso continua

### Requirement: Loja fechada com o carrinho cheio
Com a loja fechada ou pausada, o carrinho SHALL continuar guardado e editável, e MUST NOT continuar para o envio.

#### Scenario: Loja fechou
- **WHEN** a loja fecha com o carrinho aberto
- **THEN** a página diz quando ela abre e que o pedido fica guardado, e o botão diz por que está desligado

### Requirement: Mudança percebida no carrinho
Com o carrinho visível, uma mudança na loja ou no cardápio SHALL aparecer em até 60 segundos, e logo ao voltar para ele depois de 30 segundos ou mais.

#### Scenario: Produto esgota com a página aberta
- **WHEN** um produto esgota
- **THEN** o item e o total mudam sem recarregar, e o leitor de tela anuncia o aviso

### Requirement: Barra do carrinho na loja
Com itens no carrinho, a página da loja SHALL mostrar quantas unidades há e quanto somam, com o caminho para o carrinho.

#### Scenario: Volta ao cardápio
- **WHEN** o cliente volta à loja com duas unidades no carrinho
- **THEN** a barra mostra 2 e o subtotal, e leva ao carrinho

#### Scenario: Carrinho vazio
- **WHEN** não há itens
- **THEN** a barra não aparece

### Requirement: Pedido pronto para o checkout
Ao continuar, a página SHALL entregar os itens no formato do pedido do contrato, só com o que pode ser pedido, e o subtotal visto. Um pedido que o servidor recusaria em qualquer forma de entrega MUST NOT ser entregue.

#### Scenario: Pedido válido
- **WHEN** o cliente toca em "Continuar"
- **THEN** o pedido sai com produtos, tamanhos, opções, quantidades e observações

#### Scenario: Um item esgotado entre outros
- **WHEN** um dos itens acabou
- **THEN** o pedido sai sem ele

#### Scenario: Itens demais
- **WHEN** o carrinho tem mais de 50 linhas
- **THEN** a página diz quantas retirar, e o cliente não pode continuar
