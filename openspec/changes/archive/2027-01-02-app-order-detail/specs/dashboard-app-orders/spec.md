## ADDED Requirements

### Requirement: Campos opcionais do contrato
O app SHALL ler um pedido com qualquer campo opcional ausente. Um pedido assim MUST NOT impedir a leitura dos outros.

#### Scenario: Entrega sem bairro
- **WHEN** a fila traz uma entrega sem bairro
- **THEN** todos os pedidos aparecem, e esse diz só "Entrega"

## MODIFIED Requirements

### Requirement: Pedido aberto
O app SHALL abrir um pedido da fila com número, estado, horário, contato, endereço, itens com tamanho, opções e observação, subtotal, taxa, total, pagamento com orientação e registro das mudanças. Na tela larga, SHALL aparecer ao lado da lista; na estreita, em tela própria, com volta para a fila.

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

#### Scenario: Pedido encerrado pela própria pessoa
- **WHEN** a pessoa conclui, recusa ou cancela o pedido aberto
- **THEN** ele continua na tela, no estado final e sem ações, até ela voltar ou abrir outro

#### Scenario: Dados apagados
- **WHEN** o pedido não tem mais os dados do cliente
- **THEN** ele abre sem contato e sem endereço

#### Scenario: Registro com um estado que o app não conhece
- **WHEN** o registro traz uma mudança nova na API
- **THEN** o app mostra as outras
