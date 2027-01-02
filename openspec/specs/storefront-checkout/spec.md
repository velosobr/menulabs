# storefront-checkout Specification

## Purpose

Define como o cliente escolhe a entrega, se identifica, escolhe o pagamento e envia o carrinho uma vez só, sem pagar um valor que não viu.

## Requirements

### Requirement: Checkout do carrinho
O checkout SHALL mostrar e enviar o que pode ser pedido no carrinho daquela loja, com tamanhos, opções, quantidades e observações. Um item de outra loja MUST NOT aparecer nem ser enviado.

#### Scenario: Carrinho com itens
- **WHEN** o cliente abre o checkout com itens no carrinho
- **THEN** o resumo mostra cada um, o subtotal, a entrega e o total

#### Scenario: Carrinho vazio
- **WHEN** o cliente abre o checkout sem itens
- **THEN** a página leva ao cardápio, sem formulário

#### Scenario: Nada pode ser pedido
- **WHEN** todos os itens acabaram, a loja não recebe pedidos ou há linhas demais
- **THEN** o cliente volta ao carrinho, que explica o motivo

#### Scenario: Observação perdida
- **WHEN** a observação de um item não está mais guardada
- **THEN** o checkout avisa antes do envio

#### Scenario: Carrinhos de duas lojas
- **WHEN** o cliente tem itens em duas lojas e envia o pedido de uma
- **THEN** só os itens dela são enviados, e o carrinho da outra continua

### Requirement: Entrega ou retirada
O cliente SHALL escolher entre as formas que a loja oferece, e o total MUST acompanhar. Retirada MUST NOT ter taxa nem pedir endereço.

#### Scenario: Retirada
- **WHEN** o cliente escolhe retirada
- **THEN** a página mostra o endereço da loja, a taxa some do total, e nenhum endereço é enviado

#### Scenario: Taxa por bairro
- **WHEN** o cliente escolhe um bairro da lista
- **THEN** a taxa dele aparece e entra no total

#### Scenario: Uma forma só
- **WHEN** a loja só oferece retirada, ou só entrega
- **THEN** não há o que escolher, e a página já mostra a que existe

#### Scenario: Entrega abaixo do mínimo
- **WHEN** o subtotal é menor que o mínimo e o cliente escolhe entrega
- **THEN** a página diz quanto falta, e a entrega não é enviada

### Requirement: Endereço da entrega
A entrega SHALL pedir bairro, rua e número, e aceitar complemento e ponto de referência. O checkout MUST NOT consultar terceiros.

#### Scenario: Endereço incompleto
- **WHEN** falta o bairro, a rua ou o número
- **THEN** cada campo mostra o seu erro, e nada é enviado

#### Scenario: Troca para retirada
- **WHEN** o cliente preenche o endereço, escolhe retirada e volta para entrega
- **THEN** o endereço continua preenchido

### Requirement: Pagamento
O cliente SHALL escolher entre as formas que a loja aceita. O troco SHALL ser opcional, só em dinheiro, e MUST NOT ser menor que o total.

#### Scenario: Dinheiro com troco
- **WHEN** o total é R$ 64,80 e o cliente pede troco para R$ 100,00
- **THEN** a página diz que o troco será R$ 35,20, e o pedido leva o valor

#### Scenario: Troco menor que o total
- **WHEN** o valor é menor que o total, inclusive porque o total aumentou depois
- **THEN** o campo mostra o erro, e nada é enviado

#### Scenario: Outra forma de pagamento
- **WHEN** o cliente preenche o troco e depois escolhe cartão
- **THEN** o pedido vai sem troco

### Requirement: Campos com erro
Ao enviar com campos errados, a página SHALL mostrar o erro em cada um e um resumo no topo com um link para cada campo.

#### Scenario: Campos vazios
- **WHEN** o cliente toca em enviar sem preencher
- **THEN** o resumo diz quantos campos corrigir, recebe o foco, e cada link leva ao campo

#### Scenario: Campo recusado pelo servidor
- **WHEN** o servidor recusa um campo
- **THEN** o erro aparece nesse campo

### Requirement: Total visto antes do envio
Um pedido MUST NOT ser enviado com um total ou com itens diferentes dos que o cliente viu sem ele concordar.

#### Scenario: Preço mudou
- **WHEN** um preço ou a taxa muda durante o checkout, e o cliente toca em enviar
- **THEN** um diálogo mostra o total novo, o anterior e o motivo, e só envia se ele aceitar

#### Scenario: Item acabou
- **WHEN** um item acaba durante o checkout
- **THEN** o diálogo diz qual, e o pedido aceito vai sem ele

#### Scenario: Servidor recusa o total
- **WHEN** o servidor responde `TOTAL_CHANGED`
- **THEN** a página busca os valores atuais e mostra o mesmo diálogo

### Requirement: Loja que fecha durante o checkout
Quando a loja fecha ou pausa, o checkout SHALL avisar em um diálogo e manter o carrinho.

#### Scenario: Fechou antes do envio
- **WHEN** a loja fecha e o cliente toca em enviar
- **THEN** o diálogo diz quando ela abre, se souber, e que o pedido fica guardado

### Requirement: Bairro que saiu da lista
Quando o bairro escolhido não é mais atendido, a página SHALL avisar e manter o resto do que foi digitado.

#### Scenario: Bairro removido
- **WHEN** a loja tira o bairro escolhido
- **THEN** o campo mostra o erro, e o aviso oferece a retirada, se a loja tiver

### Requirement: Muitas tentativas
Com envios demais, a página SHALL dizer quanto esperar e manter os dados.

#### Scenario: Limite atingido
- **WHEN** o servidor responde 429
- **THEN** o aviso diz quantos minutos esperar

### Requirement: Um pedido por compra
Uma compra SHALL gerar no máximo um pedido, mesmo com toques repetidos, falha de rede, recarga, volta ou duas abas.

#### Scenario: Recarga depois de uma queda
- **WHEN** a resposta se perde, e o cliente recarrega e envia de novo
- **THEN** o envio usa a mesma chave de repetição

#### Scenario: Duas abas
- **WHEN** o cliente envia o mesmo carrinho em duas abas
- **THEN** só uma envia, e a outra mostra que o carrinho esvaziou

#### Scenario: Pedido alterado depois de uma queda
- **WHEN** o primeiro envio chegou, e o cliente muda o pedido e envia
- **THEN** a página diz que a loja já tem o pedido anterior, e só envia outro se ele pedir

#### Scenario: Nova compra
- **WHEN** o cliente faz outro pedido depois de um recebido
- **THEN** a chave é outra

### Requirement: Carrinho depois do envio
O carrinho SHALL ficar vazio quando a loja recebe o pedido, e MUST continuar como estava em qualquer falha.

#### Scenario: Pedido recebido
- **WHEN** o servidor confirma
- **THEN** o carrinho daquela loja fica vazio em todas as abas

#### Scenario: Falha
- **WHEN** o envio falha ou é recusado
- **THEN** os itens e os dados digitados continuam

### Requirement: Confirmação que sobrevive à recarga
Depois do envio, a página SHALL mostrar número, itens, total, entrega ou retirada e pagamento. Recarregar na mesma aba MUST mostrar o mesmo pedido.

#### Scenario: Recarga da confirmação
- **WHEN** o cliente recarrega a confirmação
- **THEN** o pedido continua na tela, e nada é enviado

#### Scenario: Novo item no carrinho
- **WHEN** o cliente põe outro item no carrinho e abre o checkout
- **THEN** a página mostra o formulário

### Requirement: Dados lembrados com consentimento
A opção de lembrar SHALL começar desmarcada. Marcada, SHALL guardar nome, celular e endereço, só naquela loja, por 90 dias desde o último pedido. O cliente MUST poder apagar na hora.

#### Scenario: Sem consentimento
- **WHEN** o cliente envia sem marcar a opção
- **THEN** nada do que ele digitou fica no aparelho

#### Scenario: Próxima compra
- **WHEN** o cliente marcou a opção em um pedido recebido e volta à loja
- **THEN** os dados aparecem, com um aviso para conferir

#### Scenario: Envio que falhou
- **WHEN** a opção está marcada e o pedido não é recebido
- **THEN** nada é guardado

#### Scenario: Apagar
- **WHEN** o cliente toca em "Apagar deste aparelho" ou desmarca a opção
- **THEN** os dados saem do aparelho na hora

#### Scenario: Outra loja
- **WHEN** o cliente abre o checkout de outra loja
- **THEN** os dados não aparecem

#### Scenario: Pagamento
- **WHEN** os dados são guardados
- **THEN** a forma de pagamento, o troco e as observações não estão entre eles
