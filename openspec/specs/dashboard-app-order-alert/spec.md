# dashboard-app-order-alert Specification

## Purpose

Chama a loja por cada pedido novo, com som e aviso na tela, até alguém o abrir, e se cala quando não há mais o que ver.

## Requirements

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

### Requirement: Pedido visto
Um pedido SHALL contar como visto quando alguém o abre neste aparelho. Estar na lista, ou aparecer ao lado dela sem ninguém o escolher, MUST NOT contar. O visto vale por aparelho e até a sessão terminar ou o app fechar.

#### Scenario: Mudança em um pedido visto
- **WHEN** um pedido já visto muda e continua Recebido
- **THEN** ele não toca de novo

#### Scenario: Volta da conexão
- **WHEN** a conexão cai e volta, mesmo com a fila inteira carregada de novo
- **THEN** um pedido já visto não toca de novo

#### Scenario: Troca de loja
- **WHEN** a pessoa abre outra loja e volta
- **THEN** os pedidos que ela já viu não tocam de novo

#### Scenario: Pedido mostrado ao lado da lista
- **WHEN** a tela larga mostra um pedido novo que ninguém escolheu
- **THEN** o alerta continua

#### Scenario: App aberto de novo
- **WHEN** o app fecha e abre com um pedido ainda Recebido
- **THEN** ele volta a tocar

### Requirement: Som só com a fila na tela
O som SHALL parar na hora quando a fila sai da tela, a loja é trocada ou a sessão termina. Uma queda da conexão MUST NOT calar o alerta de um pedido que já chegou.

#### Scenario: App fora da tela
- **WHEN** a pessoa vai para outro app com o alerta tocando
- **THEN** o som para, e volta com a fila se o pedido ainda não foi visto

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

### Requirement: Alerta que se ouve no balcão
No Android, o alerta SHALL usar o volume do despertador, e por isso toca com o aparelho no silencioso. Os botões de volume SHALL ajustar esse volume com o app aberto. No computador, SHALL usar o volume do sistema. Enquanto toca, a tela do Android MUST NOT apagar sozinha.

#### Scenario: Aparelho no silencioso
- **WHEN** um pedido chega com o Android no silencioso e a fila na tela
- **THEN** o alerta toca

#### Scenario: Computador sem saída de som
- **WHEN** o sistema não consegue tocar
- **THEN** o app continua funcionando, com o aviso na tela, e tenta de novo na próxima repetição

#### Scenario: Ninguém por perto
- **WHEN** o alerta toca por mais tempo que o limite da tela do aparelho
- **THEN** a tela continua acesa e o som continua

### Requirement: Aviso de pedido novo na tela
Junto com o som, o app SHALL mostrar acima da lista um aviso com o pedido que espera há mais tempo. Ele SHALL aparecer com qualquer filtro e também sobre um pedido aberto em tela própria, e o toque SHALL abrir esse pedido.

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
