# Tasks

## 0. Plano (PR 1)

- [x] 0.1 Medir a consulta da fila com EXPLAIN em uma loja com muitos pedidos concluídos; verificar os planos com e sem índice
- [x] 0.2 Escrever o ADR 0030 e atualizar os índices; verificar os links e que nenhuma outra branch usa o número

## 1. Registro (PR 2)

- [x] 1.1 Criar a migração com `order_events`, os registros dos pedidos antigos e o índice da fila; verificar um banco que já tinha pedidos do site e manuais, e os ataques entre lojas
- [x] 1.2 Gravar o registro dos pedidos novos e manuais e mostrá-lo no pedido, com testes antes; verificar o nome, a conta apagada e o envio repetido
- [x] 1.3 Escrever os estados finais na consulta da fila; verificar com EXPLAIN que o índice é usado
- [ ] 1.4 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [ ] 1.5 Produzir o entregável: o registro de um pedido manual no Swagger, em uma loja fictícia; verificar que o CI passou

## 2. Mudança de estado (PR 3)

- [x] 2.1 Mudar o estado, com testes antes; verificar todas as transições dos dois caminhos, as inválidas, o motivo, o pagamento e o pedido encerrado pelo identificador
- [x] 2.2 Cobrir mudanças simultâneas, repetidas, desfeitas e a espera longa; verificar registro, versão e cursor em cada caso
- [x] 2.3 Cobrir o canal, outra loja, sem sessão e loja bloqueada; verificar que nada muda nos recusados
- [x] 2.4 Mostrar o motivo na consulta pública e incluir o texto no teste de vazamento; verificar que o texto não sai
- [x] 2.5 Atualizar CONTRIBUTING e a descrição de `actor` no contrato; verificar os testes do contrato
- [ ] 2.6 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [ ] 2.7 Produzir o entregável: Swagger com todos os estados de entrega e de retirada, e a linha do tempo; verificar que o CI passou

## 3. BFF (PR 4)

- [x] 3.1 Entregar o registro e o motivo ao painel, e o motivo na resposta do envio, com testes antes; verificar o contrato
- [ ] 3.2 Provar os testes com erros propositais e anotar o que os próximos chunks recebem; verificar que cada erro faz o build falhar
- [x] 3.3 Conferir o ambiente completo, com o pedido simples do site; verificar `local-order.test.mjs`
- [ ] 3.4 Produzir o entregável: a fila do BFF com o registro de um pedido aceito; verificar que o CI passou

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar só este chunk como `done` em `docs/breakdown/graph.json` (PR 5).
