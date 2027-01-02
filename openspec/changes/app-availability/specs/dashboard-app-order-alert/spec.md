# Spec Delta

## RENAMED Requirements

- FROM: `### Requirement: Som só com a fila na tela`
- TO: `### Requirement: Som só com a loja na tela`

## MODIFIED Requirements

### Requirement: Alerta até o pedido ser visto
Enquanto a loja está na tela e há um pedido Recebido ainda não visto, o app SHALL tocar o alerta e repeti-lo a cada 4 segundos, sem limite de tempo. O som MUST parar na hora quando o último deles é visto ou deixa de estar Recebido.

#### Scenario: Pedido novo
- **WHEN** um pedido chega com a loja na tela
- **THEN** o alerta toca e se repete até alguém abrir o pedido

#### Scenario: Pedido aberto
- **WHEN** a pessoa abre o único pedido novo, pelo aviso ou pela lista
- **THEN** o som para no meio do toque

#### Scenario: Pedido aceito em outro aparelho
- **WHEN** outro aparelho muda o estado do pedido
- **THEN** o som para neste também

#### Scenario: Vários pedidos
- **WHEN** três pedidos chegam juntos e a pessoa abre um
- **THEN** um som só toca por todos, e continua pelos outros dois

#### Scenario: Pedido que não é novo
- **WHEN** a fila traz só pedidos em outro estado, inclusive um que o app não conhece
- **THEN** nada toca

#### Scenario: Pedido aceito pelo cartão
- **WHEN** a pessoa aceita o único pedido novo pelo cartão, sem o abrir
- **THEN** o som para quando o servidor confirma, e continua se o aceite falhar

### Requirement: Som só com a loja na tela
O som SHALL tocar em qualquer aba da loja e parar na hora quando a loja sai da tela, a loja é trocada ou a sessão termina. Uma queda da conexão MUST NOT calar o alerta de um pedido que já chegou.

#### Scenario: App fora da tela
- **WHEN** a pessoa vai para outro app com o alerta tocando
- **THEN** o som para, e volta com o app se o pedido ainda não foi visto

#### Scenario: Saída da conta
- **WHEN** a pessoa sai com o alerta tocando
- **THEN** o som para, e não volta com outra conta

#### Scenario: Troca de loja com o alerta tocando
- **WHEN** a pessoa abre outra loja, sem pedidos novos
- **THEN** nada toca

#### Scenario: Conexão perdida
- **WHEN** a conexão cai com um pedido ainda não visto
- **THEN** o alerta continua, junto com o aviso de falta de conexão

#### Scenario: Fila que não abre
- **WHEN** a fila dá lugar a uma tela de erro
- **THEN** nada toca

#### Scenario: Troca de aba
- **WHEN** a pessoa vai de Pedidos para Esgotados com o alerta tocando
- **THEN** ele continua, sem recomeçar

#### Scenario: Pedido que chega em outra aba
- **WHEN** um pedido chega com Esgotados na tela
- **THEN** o alerta toca

### Requirement: Aviso de pedido novo na tela
Junto com o som, o app SHALL mostrar em qualquer aba, acima da lista, um aviso com o pedido que espera há mais tempo. Ele SHALL aparecer com qualquer filtro e também sobre um pedido aberto em tela própria, e o toque SHALL abrir esse pedido.

#### Scenario: Um pedido novo
- **WHEN** há um pedido ainda não visto
- **THEN** o aviso diz o número dele, e que o toque para o som

#### Scenario: Vários pedidos novos
- **WHEN** há mais de um
- **THEN** o aviso diz quantos são e qual o toque abre, sem prometer que o som para

#### Scenario: Filtro que esconde o pedido
- **WHEN** um pedido chega com o filtro "Prontos" escolhido
- **THEN** o aviso aparece, e o toque abre o pedido

#### Scenario: Leitor de tela
- **WHEN** o aviso aparece
- **THEN** o leitor o anuncia, sem a pessoa procurar

#### Scenario: Aviso em outra aba
- **WHEN** a pessoa toca no aviso em Esgotados
- **THEN** o pedido abre em Pedidos, e o som para
