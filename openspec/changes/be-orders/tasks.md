# Tasks

## 0. Plano (PR 1)

- [x] 0.1 Escrever o ADR 0027 e atualizar os índices; verificar os links e que nenhuma outra branch usa o número

## 1. Pedido completo (PR 2)

- [x] 1.1 Criar a migração com tamanho, observação, grupos, endereço e origem; verificar um banco que já tinha pedidos e os ataques entre lojas
- [x] 1.2 Guardar tamanho, opções, unidades inclusas e observação, com testes antes; verificar que mudar ou apagar o produto não muda o pedido
- [x] 1.3 Aceitar entrega com endereço e apagar `withoutDelivery`, com testes antes; verificar entrega sem endereço, bairro de outra loja, nome do bairro copiado e retirada sem endereço guardado
- [x] 1.4 Incluir endereço e observação no teste de vazamento; verificar logs, métricas e rastreamento
- [x] 1.5 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [x] 1.6 Produzir o entregável: Swagger com o preço adulterado ignorado, em uma loja fictícia; verificar que o CI passou

## 2. Repetição e acompanhamento (PR 3)

- [x] 2.1 Devolver o mesmo pedido para a mesma chave, com testes antes; verificar envios seguidos e simultâneos, outro conteúdo, outra loja, pedido recusado e espera longa
- [x] 2.2 Criar o código de acompanhamento e completar os pedidos antigos, com testes antes; verificar o tamanho, a unicidade e que a tabela sem isolamento não tem o código
- [x] 2.3 Responder a consulta pública, com testes antes; verificar que não há dado do cliente, código desconhecido, código de outra loja e loja bloqueada
- [x] 2.4 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [x] 2.5 Produzir o entregável: Swagger com o envio repetido devolvendo o mesmo pedido; verificar que o CI passou

## 3. Pedido manual (PR 4)

- [ ] 3.1 Lançar o pedido manual, com testes antes; verificar loja fechada, pausada, abaixo do mínimo, item fora do cardápio, sem telefone, sem sessão e por quem não é da loja
- [ ] 3.2 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [ ] 3.3 Produzir o entregável: Swagger com o pedido manual aceito com a loja fechada; verificar que o CI passou

## 4. BFF (PR 5)

- [ ] 4.1 Repassar o pedido completo e apagar `unsupportedFields`, com testes antes; verificar o que chega ao backend e a resposta sem dado do cliente
- [ ] 4.2 Entregar origem, endereço, itens completos e link de acompanhamento ao painel, com testes antes; verificar o contrato e um pedido manual sem telefone
- [ ] 4.3 Cobrir o envio repetido no teste do ambiente local; verificar com o ambiente no ar, junto com o pedido simples do site
- [ ] 4.4 Provar os testes com erros propositais, atualizar CONTRIBUTING e os chunks que recebem trabalho; verificar que cada erro faz o build falhar
- [ ] 4.5 Produzir o entregável: a resposta do BFF para o envio repetido e a fila com o pedido completo; verificar que o CI passou

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar só este chunk como `done` em `docs/breakdown/graph.json` (PR 6).
