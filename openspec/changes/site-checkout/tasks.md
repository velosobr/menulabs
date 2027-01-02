# Tasks

## 1. Checkout que vende o carrinho (PR 2)

- [x] 1.1 Mandar na página o cardápio, os modelos e o endereço da loja, com testes no BFF antes; verificar texto hostil, loja inexistente e página sem JavaScript
- [x] 1.2 Abrir o checkout por "Continuar" e mostrar o resumo do carrinho, com testes no Chrome antes; verificar carrinho vazio, sem item válido e de outra loja
- [x] 1.3 Enviar os itens do carrinho e esvaziá-lo só com a confirmação, com testes antes; verificar o corpo contra o contrato e o carrinho depois de cada falha
- [x] 1.4 Manter a confirmação ao recarregar, com testes antes; verificar que nada do cliente fica na aba
- [x] 1.5 Comprar pelo carrinho em `customer.mjs`, `local-order.test.mjs` e `phone.mjs`; verificar `OrderJourneyTest` sem mudança no `app/`
- [x] 1.6 Medir no CI o checkout com o carrinho cheio; verificar o limite de 3 s
- [x] 1.7 Provar os testes com erros propositais: item de outra loja, carrinho perdido depois de uma falha, carrinho cheio depois do envio e dado pessoal fora do pedido; verificar que cada um faz a verificação falhar
- [x] 1.8 Produzir o entregável: prints da retirada e da confirmação ao lado do design; verificar que o CI passou

## 2. Entrega e pagamento (PR 3)

- [x] 2.1 Levar formas de pagamento e nomes dos bairros à página, com testes antes; verificar lojas com uma forma só
- [x] 2.2 Escolher entrega ou retirada, com bairro e endereço, com testes antes; verificar taxa, total e corpo do pedido
- [x] 2.3 Escolher o pagamento, com troco, com testes antes; verificar os valores digitados como as pessoas escrevem
- [x] 2.4 Mostrar os erros nos campos e no resumo, com testes antes; verificar foco, links e leitor de tela
- [x] 2.5 Provar os testes com erros propositais: total diferente do Kotlin, troco menor que o total e retirada com taxa; verificar que cada um faz a verificação falhar
- [x] 2.6 Produzir o entregável: prints de entrega, pagamentos e erros ao lado do design; verificar que o CI passou

## 3. Repetição e avisos do design (PR 4)

- [x] 3.1 Guardar a chave até a resposta, com testes antes; verificar recarga, volta, duas abas, 2 horas e nova compra
- [x] 3.2 Trocar o aviso de pedido repetido pela promessa do design; verificar contra o backend local que repetir devolve o mesmo pedido
- [x] 3.3 Perguntar quando o total muda e avisar quando a loja fecha, com testes antes; verificar mudança vista pela página e recusa do servidor
- [x] 3.4 Avisar do bairro que saiu da lista e das muitas tentativas, com testes antes; verificar que nada digitado se perde
- [x] 3.5 Provar os testes com erros propositais: pedido duplicado e bairro não atendido, entre outros; verificar que cada um faz a verificação falhar
- [x] 3.6 Produzir o entregável: vídeo no celular com toques repetidos e um pedido só, e prints de cada aviso ao lado do design; verificar que o CI passou

## 4. Dados lembrados (PR 5)

- [ ] 4.1 Lembrar, mostrar e apagar os dados, com testes antes; verificar prazo, outra loja, envio que falhou e conteúdo inválido
- [ ] 4.2 Atualizar o CONTRIBUTING; verificar os comandos
- [ ] 4.3 Provar os testes com erros propositais: dado guardado sem consentimento, em endereço e no console; verificar que cada um faz a verificação falhar
- [ ] 4.4 Produzir o entregável: print ao lado do design; verificar que o CI passou

## 5. Situações fora do design (PR 6)

- [ ] 5.1 Mostrar bairro não escolhido, entrega abaixo do mínimo, item que acabou e observação perdida, com testes antes; verificar quando o pedido pode sair
- [ ] 5.2 Mostrar pedido anterior que já chegou, recusa sem explicação e loja sem pagamento, com testes antes; verificar que só o cliente pede outro envio
- [ ] 5.3 Provar os testes com erros propositais, inclusive entrega abaixo do mínimo; verificar que cada um faz a verificação falhar
- [ ] 5.4 Produzir o entregável: prints de cada situação, com a aprovação do mantenedor antes do merge

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar o chunk como `done` em `docs/breakdown/graph.json`, gerando com `docs/breakdown/render.py` (PR 7).
