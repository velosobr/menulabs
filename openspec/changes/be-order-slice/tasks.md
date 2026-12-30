# Tasks

## 1. Criação do pedido (PR 1)

- [x] 1.1 Acrescentar o erro de regra ao formato comum, com teste antes; verificar 422 com `RULE_VIOLATION`, campo e parâmetros
- [x] 1.2 Criar o módulo `:backend:orders`, a migração e as linhas de exemplo; verificar que as regras das tabelas e os ataques passam
- [x] 1.3 Criar o cardápio por interface, com o fictício no perfil `local`; verificar que fora dele todo pedido é recusado
- [x] 1.4 Criar o pedido em uma transação, com testes antes; verificar os cenários de `order-placement`
- [x] 1.5 Incluir o pedido real no teste de vazamento; verificar que registrar a requisição o faz falhar
- [x] 1.6 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [x] 1.7 Produzir o entregável: Swagger criando um pedido; verificar que o CI passou

## 2. Mudanças e tempo real (PR 2)

- [ ] 2.1 Gravar a mudança com o pedido e criar a fila e a consulta por cursor, com testes antes; verificar 410, ordem e isolamento
- [ ] 2.2 Criar o canal, com testes antes; verificar chegada, reconexão, simultaneidade, pedido desfeito, aviso perdido e outra loja
- [ ] 2.3 Encerrar os canais no desligamento; verificar com um canal aberto
- [ ] 2.4 Incluir a fila e o canal no teste de vazamento; verificar que ele passa
- [ ] 2.5 Provar os testes com erros propositais, inclusive evento perdido na reconexão e pedido de outra loja; verificar que cada um faz o build falhar
- [ ] 2.6 Escrever o ADR 0009 e atualizar o breakdown e o README; verificar os links
- [ ] 2.7 Produzir o entregável: log do evento chegando após a reconexão, no ambiente completo; verificar que o CI passou

## Workflow follow-up

- Arquivar a mudança e marcar o chunk como `done` em `docs/breakdown/graph.json`, com o próximo como `next` (PR 3).
