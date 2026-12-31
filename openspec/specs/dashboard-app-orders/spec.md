# dashboard-app-orders Specification

## Purpose

Mostra ao lojista, no Android e no desktop, os pedidos em aberto da loja, atualizados em tempo real, e deixa claro quando a lista pode estar desatualizada.

## Requirements

### Requirement: Pedidos em aberto
O app SHALL mostrar os pedidos em aberto da loja, do mais novo para o mais antigo, com número, estado, tempo desde o envio, cliente e forma de entrega. Na tela estreita, mostra também o total e os itens. Um pedido encerrado e sem devolução pendente MUST sair da lista.

#### Scenario: Pedido novo
- **WHEN** um pedido chega com a lista aberta
- **THEN** ele aparece no topo, sem ação da pessoa

#### Scenario: Pedido encerrado
- **WHEN** um pedido da lista é concluído em outro aparelho
- **THEN** ele sai da lista

#### Scenario: Lista rolada
- **WHEN** um pedido chega com a pessoa no topo da lista
- **THEN** o pedido novo fica visível

#### Scenario: Sem pedidos
- **WHEN** a loja não tem pedidos em aberto
- **THEN** o app diz que está tudo em dia

#### Scenario: Estado que o app não conhece
- **WHEN** um pedido traz um estado novo na API
- **THEN** ele continua na lista, sem o nome do estado

### Requirement: Nenhum pedido perdido
Uma queda MUST NOT esconder um pedido. O app SHALL voltar com o último cursor aplicado e receber tudo o que faltou.

#### Scenario: Pedidos durante a queda
- **WHEN** a conexão cai, pedidos chegam e a rede volta
- **THEN** todos aparecem

#### Scenario: Evento cortado
- **WHEN** a conexão cai no meio de um evento
- **THEN** o evento incompleto é ignorado, e o pedido chega na volta

#### Scenario: Cursor vencido
- **WHEN** o servidor recusa o cursor com `CURSOR_EXPIRED`
- **THEN** o app carrega a fila de novo, troca a lista por ela e segue do cursor novo

#### Scenario: Mudança ilegível
- **WHEN** o app não consegue ler uma mudança
- **THEN** ele não avança além dela e carrega a fila de novo

### Requirement: Nenhum pedido repetido
O app SHALL manter, de cada pedido, só a maior versão recebida.

#### Scenario: Mudança repetida
- **WHEN** a mesma mudança chega duas vezes
- **THEN** o pedido aparece uma vez

#### Scenario: Versão antiga
- **WHEN** uma versão anterior chega depois da mais nova, mesmo de um pedido encerrado
- **THEN** a lista não muda

### Requirement: Nova tentativa espaçada
Depois de uma queda, o app SHALL tentar de novo sozinho, sem limite de tentativas. A espera MUST começar no tempo pedido pelo servidor, crescer a cada falha e nunca passar de 30 segundos.

#### Scenario: Falhas seguidas
- **WHEN** várias tentativas falham
- **THEN** cada espera é maior que a anterior, até o limite

#### Scenario: Servidor fora do ar
- **WHEN** a resposta é 503 com `Retry-After`
- **THEN** o app espera pelo menos esse tempo e tenta de novo

#### Scenario: Conexão que voltou a ser estável
- **WHEN** a conexão funciona e cai mais tarde
- **THEN** a espera recomeça do início

#### Scenario: Conexão em silêncio
- **WHEN** nada chega por 10 segundos, nem um sinal de vida
- **THEN** o app considera a conexão perdida e volta

### Requirement: Falta de conexão visível
Sem conexão por mais de 3 segundos, o app SHALL manter a lista e avisar que pedidos novos não vão aparecer, com o horário do último contato com o servidor. O aviso MUST sair quando a conexão voltar.

#### Scenario: Rede caiu
- **WHEN** a rede fica fora por mais de 3 segundos
- **THEN** o aviso aparece acima da lista, com o horário

#### Scenario: Queda curta
- **WHEN** a conexão volta em menos de 3 segundos
- **THEN** nenhum aviso aparece

#### Scenario: Primeira abertura sem conexão
- **WHEN** a fila nunca foi carregada e o servidor não responde
- **THEN** o app explica que não conseguiu abrir a fila, continua tentando e oferece tentar na hora

#### Scenario: Erro que não passa sozinho
- **WHEN** a versão não é mais aceita ou a loja não existe
- **THEN** o app explica o motivo e só tenta de novo quando a pessoa pedir

#### Scenario: Renovação que não funciona
- **WHEN** a rede cai enquanto o app renova a sessão
- **THEN** a lista continua na tela, com o mesmo aviso de falta de conexão

### Requirement: Volta do segundo plano
Fora da tela por mais de 5 segundos, o app SHALL fechar a conexão. Ao voltar, SHALL mostrar a última lista e receber o que mudou, a partir do último cursor.

#### Scenario: Pedido com o app em segundo plano
- **WHEN** um pedido chega com o app em segundo plano e a pessoa volta ao app
- **THEN** a lista anterior aparece na hora, e o pedido entra em seguida

#### Scenario: Tela girada
- **WHEN** o aparelho é girado
- **THEN** a conexão continua a mesma

### Requirement: Somente a própria loja
O app SHALL mostrar somente pedidos da loja aberta.

#### Scenario: Pedido de outra loja
- **WHEN** outra loja recebe um pedido
- **THEN** ele não aparece

### Requirement: Fila só durante a sessão
A fila SHALL existir só enquanto a sessão existe. Quando ela termina, o app SHALL fechar o canal ao vivo e apagar os pedidos da memória.

#### Scenario: Saída ou fim da sessão
- **WHEN** a sessão termina com a fila aberta
- **THEN** o canal fecha na hora, sem esperar o tempo do segundo plano

#### Scenario: Outra conta no mesmo aparelho
- **WHEN** outra conta entra
- **THEN** nenhum pedido da conta anterior aparece, nem por um instante
