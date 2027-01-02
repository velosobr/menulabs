# dashboard-app-order-handling Specification

## Purpose

Define como a equipe da loja atende um pedido pelo app: aceitar, recusar, cancelar, avançar o estado, confirmar o Pix, avisar o cliente no WhatsApp e abrir o endereço no mapa, sem mostrar uma mudança que o servidor não confirmou.

## Requirements

### Requirement: Somente ações possíveis
O app SHALL oferecer, para cada pedido, no máximo um próximo passo e uma saída (recusar ou cancelar), e só quando o servidor os permite para aquele pedido. Uma ação MUST NOT aparecer quando falta um pagamento que ela exige.

#### Scenario: Pedido recebido
- **WHEN** um pedido está Recebido
- **THEN** o app oferece aceitar e recusar

#### Scenario: A receber na entrega
- **WHEN** uma entrega em dinheiro saiu, ou uma retirada em dinheiro está pronta
- **THEN** um toque confirma o valor recebido e conclui

#### Scenario: Devolução pendente
- **WHEN** um pedido pago foi recusado ou cancelado
- **THEN** o app oferece só marcar a devolução

#### Scenario: Pix pendente
- **WHEN** um pedido aceito tem o Pix a conferir
- **THEN** o app oferece confirmar o Pix, e não oferece começar o preparo

#### Scenario: Servidor não permite
- **WHEN** o servidor não lista um estado entre os próximos
- **THEN** o app não oferece a ação que leva a ele

#### Scenario: Estado que o app não conhece
- **WHEN** um pedido traz um estado novo na API
- **THEN** o app não oferece ação nenhuma e diz que é preciso atualizar o app

#### Scenario: Forma de pagamento que o app não conhece
- **WHEN** o próximo passo depende de um pagamento pendente de uma forma nova
- **THEN** o app não oferece esse passo

### Requirement: Ações só onde o servidor as atende
O app SHALL mostrar as ações somente quando a sua configuração diz que o servidor as atende. Sem isso, o detalhe MUST continuar completo, sem botão que sempre falha.

#### Scenario: Servidor ainda sem as mudanças
- **WHEN** o app aponta para o ambiente real de hoje
- **THEN** nenhum botão de ação aparece, no detalhe nem no cartão

### Requirement: Recusa e cancelamento sem acidente
Recusar e cancelar SHALL abrir uma escolha de motivo, e só enviar depois que a pessoa escolher um e confirmar. Nenhum motivo MUST vir escolhido. "Outro motivo" SHALL exigir um texto de até 200 caracteres.

#### Scenario: Sem motivo
- **WHEN** a pessoa abre a recusa e ainda não escolheu o motivo
- **THEN** o botão de recusar está desligado

#### Scenario: Outro motivo sem texto
- **WHEN** a pessoa escolhe "Outro motivo" e escreve só espaços
- **THEN** o botão continua desligado

#### Scenario: Pedido já pago
- **WHEN** a pessoa cancela um pedido pago
- **THEN** a escolha avisa o valor a devolver antes da confirmação

#### Scenario: Motivo que não se aplica
- **WHEN** o pedido é uma retirada paga em dinheiro
- **THEN** "Fora da área de entrega" e "Pix não pago" não aparecem

### Requirement: Confirmação do dinheiro
Confirmar o Pix e marcar uma devolução SHALL pedir uma segunda confirmação, com o valor. A do Pix SHALL orientar a conferir o extrato do banco, e não o comprovante.

#### Scenario: Ainda não caiu
- **WHEN** a pessoa toca em "Ainda não"
- **THEN** nada é enviado

#### Scenario: Devolução
- **WHEN** a pessoa confirma que já devolveu
- **THEN** o pagamento fica como devolvido, e o pedido deixa a fila

### Requirement: Um envio por vez
Cada pedido SHALL ter no máximo uma mudança em andamento. Enquanto ela acontece, e por pelo menos 1 segundo desde o toque quando o pedido muda, o botão SHALL mostrar que está enviando e nenhuma ação daquele pedido MUST aceitar outro toque.

#### Scenario: Toque duplo
- **WHEN** a pessoa toca duas vezes seguidas em "Aceitar pedido"
- **THEN** o pedido é aceito uma vez, e o preparo não começa

#### Scenario: Falha rápida
- **WHEN** a mudança falha na hora e a pessoa toca em "Tentar de novo"
- **THEN** o novo envio começa sem esperar

#### Scenario: Dois pedidos
- **WHEN** um pedido está enviando e a pessoa aceita outro
- **THEN** os dois são aceitos

### Requirement: Mudança confirmada pelo servidor
O app SHALL mostrar o novo estado só depois que o servidor o confirmar, pela resposta ou pelo canal ao vivo.

#### Scenario: Resposta mais rápida que o canal
- **WHEN** a resposta chega antes da mudança ao vivo
- **THEN** o pedido já aparece no novo estado, e a mudança ao vivo não o repete

#### Scenario: Canal mais rápido que a resposta
- **WHEN** o canal traz o novo estado antes da resposta
- **THEN** o envio termina com sucesso

### Requirement: Mudou em outro aparelho
Quando o servidor recusa uma mudança porque o pedido já mudou, o app SHALL buscar o pedido, mostrar o estado atual e dizer quem o mudou, se souber. Ele MUST NOT tratar a recusa como sucesso.

#### Scenario: Outra pessoa já avançou
- **WHEN** a loja tenta cancelar um pedido que João já começou a preparar, e o servidor recusa
- **THEN** o pedido mostra Em preparo, com um aviso de que João já começou o preparo

#### Scenario: Motivo aberto
- **WHEN** a escolha do motivo está aberta e o pedido deixa de poder ser recusado
- **THEN** ela se fecha, e o aviso aparece

### Requirement: Resposta que não chegou
Quando a resposta de uma mudança se perde, o app SHALL perguntar ao servidor como o pedido está antes de dizer que falhou. Ele MUST NOT repetir a mudança sozinho.

#### Scenario: A mudança valeu
- **WHEN** a resposta se perde e o pedido já está no novo estado
- **THEN** o app mostra o novo estado, sem erro

#### Scenario: A mudança não valeu
- **WHEN** a resposta se perde e o pedido continua como estava
- **THEN** um aviso rápido diz que não deu certo e oferece tentar de novo, com o mesmo motivo

#### Scenario: Ninguém sabe
- **WHEN** a pergunta também fica sem resposta
- **THEN** o aviso diz que não deu para saber se a mudança valeu, e oferece tentar de novo

### Requirement: Sem conexão, sem ações
Enquanto o aviso de falta de conexão estiver na tela, todas as ações SHALL ficar desligadas, no detalhe, no cartão e em uma confirmação já aberta. WhatsApp e mapa continuam ligados.

#### Scenario: Conexão que volta
- **WHEN** a conexão volta
- **THEN** as ações voltam a funcionar

### Requirement: Próximo passo no cartão
Na tela estreita, cada cartão da fila SHALL ter um botão com o próximo passo do pedido, o mesmo do detalhe. O primeiro da lista SHALL ter a cor forte.

#### Scenario: Aceitar pela fila
- **WHEN** a pessoa toca em "Aceitar pedido" no cartão
- **THEN** o pedido é aceito sem sair da fila

#### Scenario: Pix pelo cartão
- **WHEN** a pessoa toca em "Confirmar Pix recebido" no cartão
- **THEN** a mesma confirmação do detalhe aparece

#### Scenario: Sem próximo passo
- **WHEN** o pedido não tem um próximo passo possível
- **THEN** o cartão não tem botão

### Requirement: Conversa com o cliente
O app SHALL abrir o WhatsApp do cliente com a mensagem do estado atual já escrita e o link de acompanhamento. Quem envia é a pessoa. O texto escrito em "Outro motivo" MUST NOT aparecer na mensagem.

#### Scenario: Pedido sem telefone
- **WHEN** um pedido manual não tem telefone
- **THEN** o botão do WhatsApp não aparece

#### Scenario: Sem o aplicativo
- **WHEN** o aparelho não tem o WhatsApp
- **THEN** a página do WhatsApp abre no navegador

#### Scenario: Nada consegue abrir
- **WHEN** o aparelho não tem nem navegador
- **THEN** o app avisa que não conseguiu abrir, e continua funcionando

### Requirement: Endereço no mapa
Em uma entrega com endereço, o app SHALL abrir o mapa nesse endereço: no Android, no aplicativo de mapas; no computador, no navegador.

#### Scenario: Android sem aplicativo de mapas
- **WHEN** nenhum aplicativo abre o endereço
- **THEN** o mapa abre no navegador

#### Scenario: Retirada ou endereço apagado
- **WHEN** o pedido não tem endereço
- **THEN** o botão do mapa não aparece

### Requirement: Dados do cliente na memória
O app SHALL manter nome, telefone, endereço e observações só na memória, e só dos pedidos em aberto ou na tela. De um pedido encerrado MUST ficar só o identificador e a versão. Esses dados MUST NOT aparecer em logs nem na descrição de um erro.

#### Scenario: Pedido encerrado
- **WHEN** um pedido sai da fila e ninguém o está vendo
- **THEN** os dados do cliente saem da memória

#### Scenario: Pedido em um texto técnico
- **WHEN** um pedido vira texto, como em uma mensagem de erro
- **THEN** o texto não tem nome, telefone, endereço nem observação
