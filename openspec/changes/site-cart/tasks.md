# Tasks

## 1. Regra do total (PR 2)

- [x] 1.1 Calcular em `rules-ts/` o total do pedido, com os testes antes; verificar todos os casos de `order-total.json`
- [x] 1.2 Expor os valores de um pedido que quebra uma regra, com testes antes; verificar o total abaixo do mínimo
- [x] 1.3 Provar os testes com erros propositais, inclusive total diferente do Kotlin; verificar que cada um faz a verificação falhar
- [x] 1.4 Produzir o entregável: log com os casos da tabela; verificar que o CI passou

## 2. Carrinho guardado (PR 3)

- [x] 2.1 Guardar o carrinho por loja, com testes antes; verificar itens iguais, limite de 50, prazo, conteúdo inválido e observação só na aba
- [x] 2.2 Provar os testes com erros propositais: carrinho perdido ao recarregar, item de uma loja no carrinho de outra, aba que apaga a outra e observação que sobrevive à aba; verificar que cada um faz a verificação falhar
- [x] 2.3 Produzir o entregável: log dos testes; verificar que o CI passou

## 3. Página do carrinho (PR 4)

- [x] 3.1 Mandar o cardápio e os modelos na página do carrinho, com testes no BFF antes; verificar texto hostil e loja inexistente
- [x] 3.2 Mostrar itens, quantidade, total, carrinho vazio e pedido mínimo, com testes no Chrome antes; verificar recarga, duas lojas, duas abas, teclado e letra em 200%
- [x] 3.3 Abrir o carrinho ao adicionar e mostrar a barra "Ver carrinho", com testes antes; verificar a volta pelo navegador
- [x] 3.4 Entregar o pedido no evento `order-ready`, com testes antes; verificar contra o contrato
- [x] 3.5 Medir no CI o carrinho cheio; verificar o limite de 3 s
- [x] 3.6 Atualizar o CONTRIBUTING, inclusive a exceção da observação; verificar os comandos
- [x] 3.7 Provar os testes no Chrome com os mesmos erros propositais, e com total diferente do servidor; verificar que cada um faz a verificação falhar
- [x] 3.8 Produzir o entregável: prints vazio, abaixo do mínimo e completo, ao lado do design; verificar que o CI passou

## 4. Edição e avisos do design (PR 5)

- [ ] 4.1 Remover com desfazer, com testes antes; verificar posição, foco e último item
- [ ] 4.2 Editar um item, com testes antes; verificar troca no lugar, itens que ficam iguais e edição abandonada
- [ ] 4.3 Mostrar item esgotado, preço que mudou e loja que fechou, com testes antes; verificar a releitura e o pedido entregue
- [ ] 4.4 Provar os testes com erros propositais: edição que duplica, esgotado que segue para o checkout e preço antigo sem aviso; verificar que cada um faz a verificação falhar
- [ ] 4.5 Produzir o entregável: vídeo no celular, da montagem ao carrinho, com edição e remoção, e prints ao lado do design; verificar que o CI passou

## 5. Situações fora do design (PR 6)

- [ ] 5.1 Mostrar escolha que acabou e observação perdida, com testes antes; verificar que levam à edição
- [ ] 5.2 Mostrar taxa por bairro, loja que só entrega abaixo do mínimo, loja pausada e linhas demais, com testes antes; verificar quando o pedido pode continuar
- [ ] 5.3 Avisar quando o navegador não guarda ou não tem JavaScript, com testes antes; verificar que as escolhas ficam
- [ ] 5.4 Provar os testes com erros propositais, inclusive pedido abaixo do mínimo que continua; verificar que cada um faz a verificação falhar
- [ ] 5.5 Produzir o entregável: prints de cada situação, com a aprovação do mantenedor antes do merge

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar o chunk como `done` em `docs/breakdown/graph.json`, gerando com `docs/breakdown/render.py` (PR 7).
