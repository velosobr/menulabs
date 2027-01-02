## MODIFIED Requirements

### Requirement: Alerta até o pedido ser visto
Enquanto a fila está na tela e há um pedido Recebido ainda não visto, o app SHALL tocar o alerta e repeti-lo a cada 4 segundos, sem limite de tempo. O som MUST parar na hora quando o último deles é visto ou deixa de estar Recebido.

#### Scenario: Pedido novo
- **WHEN** um pedido chega com a fila na tela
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
