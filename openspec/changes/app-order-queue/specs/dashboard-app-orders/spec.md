# Spec Delta

## MODIFIED Requirements

### Requirement: Pedidos em aberto
O app SHALL mostrar os pedidos em aberto da loja, do mais novo para o mais antigo, com número, estado, tempo desde o envio, cliente e forma de entrega. Na tela estreita, mostra também o total, os itens e a forma de pagamento, com destaque quando a loja precisa conferir um Pix ou devolver um valor. Um pedido encerrado e sem devolução pendente MUST sair da lista.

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

#### Scenario: Pix a conferir
- **WHEN** um pedido com Pix ainda não foi confirmado
- **THEN** o cartão diz isso com destaque

#### Scenario: Devolução pendente
- **WHEN** um pedido pago foi cancelado
- **THEN** ele continua na lista, com o valor a devolver

#### Scenario: Forma de pagamento que o app não conhece
- **WHEN** um pedido traz uma forma de pagamento nova na API
- **THEN** ele continua na lista, sem essa linha

### Requirement: Falta de conexão visível
Sem conexão por mais de 3 segundos, o app SHALL manter a lista e avisar que pedidos novos não vão aparecer, com o horário do último contato com o servidor. O aviso SHALL aparecer com qualquer filtro e também sobre um pedido aberto em tela própria. Ele MUST sair quando a conexão voltar.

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

#### Scenario: Queda com um pedido aberto
- **WHEN** a rede cai com um pedido aberto no celular
- **THEN** o aviso aparece acima dele

## ADDED Requirements

### Requirement: Filtros por status
A fila SHALL oferecer os filtros Todos, Novos, Em andamento, Prontos e Devolver, cada um com a quantidade. Um filtro sem pedidos MUST NOT aparecer, e Todos aparece sempre que há pedidos.

| Filtro | Pedidos |
|---|---|
| Novos | Recebido |
| Em andamento | Aceito e Em preparo |
| Prontos | Pronto e Saiu para entrega |
| Devolver | Com devolução pendente, em qualquer estado |

#### Scenario: Filtro escolhido
- **WHEN** a pessoa escolhe "Prontos"
- **THEN** só os pedidos prontos ou em entrega aparecem

#### Scenario: Pedido que muda de estado
- **WHEN** um pedido sai do filtro escolhido
- **THEN** ele deixa a lista, e as quantidades mudam na hora

#### Scenario: Filtro que ficou vazio
- **WHEN** o último pedido do filtro escolhido sai dele
- **THEN** a fila volta para Todos

#### Scenario: Estado que o app não conhece
- **WHEN** há um pedido em um estado novo na API
- **THEN** ele aparece em Todos e conta nele

### Requirement: Pedido aberto
O app SHALL abrir um pedido da fila com número, estado, tempo, cliente, forma de entrega, itens, total e pagamento. Na tela larga, SHALL aparecer ao lado da lista; na estreita, em tela própria, com volta para a fila.

#### Scenario: Celular
- **WHEN** a pessoa toca em um pedido e depois volta, pelo botão da tela ou do sistema
- **THEN** a fila aparece como estava

#### Scenario: Tela larga sem escolha
- **WHEN** a fila abre na tela larga
- **THEN** o primeiro pedido aparece ao lado, e um pedido novo não toma o lugar dele

#### Scenario: Mudança em outro aparelho
- **WHEN** o pedido aberto muda de estado
- **THEN** o que está na tela muda junto

#### Scenario: Pedido aberto que saiu da fila
- **WHEN** o pedido aberto é concluído em outro aparelho
- **THEN** o celular volta para a fila, e a tela larga mostra outro pedido

#### Scenario: Janela que muda de tamanho
- **WHEN** a janela fica estreita ou larga com um pedido aberto
- **THEN** o mesmo pedido continua aberto

### Requirement: Menu da loja
Na tela larga, o app SHALL mostrar o menu com o nome da loja aberta. O menu SHALL listar só o que já existe no app, e MUST NOT dizer se a loja está aberta sem saber. "Suas lojas", onde fica Sair, SHALL estar a um toque da fila em qualquer largura.

#### Scenario: Nome da loja
- **WHEN** a fila abre na tela larga
- **THEN** o menu mostra o nome da loja, vindo da conta

#### Scenario: Nome que não chegou
- **WHEN** a conta não responde
- **THEN** a fila funciona sem o nome, e ele aparece quando a conta responder

#### Scenario: Caminho para sair
- **WHEN** a pessoa toca no ícone de loja, na tela larga ou estreita
- **THEN** "Suas lojas" abre, com Sair
