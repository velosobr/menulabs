# Tasks

## 1. Plano (PR 1)

- [x] 1.1 Escrever a proposta, as especificações, o design e o ADR 24; verificar com `openspec validate app-order-queue --strict`

## 2. Menu, filtros e pagamento (PR 2)

- [ ] 2.1 Ler o pagamento do pedido e mostrá-lo no cartão; verificar cada forma, a devolução e uma forma desconhecida
- [ ] 2.2 Filtrar por status, com quantidades; verificar estado desconhecido, filtro que fica vazio e pedido que muda de estado
- [ ] 2.3 Mostrar o menu com o nome da loja; verificar conta sem resposta, tela larga e estreita e o caminho até Sair
- [ ] 2.4 Produzir o entregável: telas ao lado do design, em claro e escuro, e a lista de erros propositais; verificar que o CI passou

## 3. Pedido aberto (PR 3)

- [ ] 3.1 Abrir um pedido ao lado da lista ou em tela própria; verificar volta, mudança de estado, saída da fila e troca de tamanho
- [ ] 3.2 Mostrar o aviso de conexão também sobre o pedido aberto; verificar no celular
- [ ] 3.3 Produzir o entregável: telas ao lado do design e a lista de erros propositais; verificar que o CI passou

## 4. Alerta (PR 4)

- [ ] 4.1 Tocar e repetir até o pedido ser visto; verificar vários pedidos, reconexão, cursor vencido, outro aparelho e fila com erro
- [ ] 4.2 Calar ao sair da tela, trocar de loja e sair da conta; verificar com o app inteiro
- [ ] 4.3 Tocar no Android e no computador; verificar silencioso, botões de volume, tela acesa e computador sem som
- [ ] 4.4 Mostrar o aviso de pedido novo; verificar com filtro, com vários pedidos, sobre um pedido aberto e com leitor de tela
- [ ] 4.5 Produzir o entregável: telas ao lado do design e a lista de erros propositais; verificar que o CI passou

## 5. Vídeos (PR 5)

- [ ] 5.1 Produzir o entregável: vídeo com som do pedido chegando e da conexão caindo, no Android e no desktop, contra o BFF local; verificar o som na faixa de áudio e que o CI passou

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar o chunk como `done` em `docs/breakdown/graph.json` (PR 5).
