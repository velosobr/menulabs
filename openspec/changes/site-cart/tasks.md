# Tasks

## 1. Regra do total (PR 2)

- [ ] 1.1 Calcular em `rules-ts/` o total do pedido, com os testes antes; verificar todos os casos de `order-total.json`
- [ ] 1.2 Expor os valores de um pedido que quebra uma regra, com testes antes; verificar o total abaixo do mínimo
- [ ] 1.3 Provar os testes com erros propositais, inclusive total diferente do Kotlin; verificar que cada um faz a verificação falhar
- [ ] 1.4 Produzir o entregável: log com os casos da tabela; verificar que o CI passou

## 2. Carrinho com itens (PR 3)

- [ ] 2.1 Guardar o carrinho por loja, com testes antes; verificar itens iguais, limite de 50, prazo, conteúdo inválido e observação só na aba
- [ ] 2.2 Mandar o cardápio e os modelos na página do carrinho, com testes no BFF antes; verificar texto hostil e loja inexistente
- [ ] 2.3 Mostrar itens, quantidade, total, carrinho vazio e pedido mínimo, com testes no Chrome antes; verificar recarga, duas lojas, duas abas, teclado e letra em 200%
- [ ] 2.4 Abrir o carrinho ao adicionar e mostrar a barra "Ver carrinho", com testes antes; verificar a volta pelo navegador
- [ ] 2.5 Entregar o pedido no evento `order-ready`, com testes antes; verificar contra o contrato
- [ ] 2.6 Medir no CI o carrinho cheio; verificar o limite de 3 s
- [ ] 2.7 Atualizar o CONTRIBUTING, inclusive a exceção da observação; verificar os comandos
- [ ] 2.8 Provar os testes com erros propositais: carrinho perdido ao recarregar, item de uma loja no carrinho de outra, aba que apaga a outra e observação que sobrevive à aba; verificar que cada um faz a verificação falhar
- [ ] 2.9 Produzir o entregável: prints vazio, abaixo do mínimo e completo, ao lado do design; verificar que o CI passou

## 3. Edição e avisos do design (PR 4)

- [ ] 3.1 Remover com desfazer, com testes antes; verificar posição, foco e último item
- [ ] 3.2 Editar um item, com testes antes; verificar troca no lugar, itens que ficam iguais e edição abandonada
- [ ] 3.3 Mostrar item esgotado, preço que mudou e loja que fechou, com testes antes; verificar a releitura e o pedido entregue
- [ ] 3.4 Provar os testes com erros propositais: edição que duplica, esgotado que segue para o checkout e preço antigo sem aviso; verificar que cada um faz a verificação falhar
- [ ] 3.5 Produzir o entregável: vídeo no celular, da montagem ao carrinho, com edição e remoção, e prints ao lado do design; verificar que o CI passou

## 4. Situações fora do design (PR 5)

- [ ] 4.1 Mostrar escolha que acabou e observação perdida, com testes antes; verificar que levam à edição
- [ ] 4.2 Mostrar taxa por bairro, loja que só entrega abaixo do mínimo, loja pausada e linhas demais, com testes antes; verificar quando o pedido pode continuar
- [ ] 4.3 Avisar quando o navegador não guarda ou não tem JavaScript, com testes antes; verificar que as escolhas ficam
- [ ] 4.4 Provar os testes com erros propositais, inclusive pedido abaixo do mínimo que continua; verificar que cada um faz a verificação falhar
- [ ] 4.5 Produzir o entregável: prints de cada situação, com a aprovação do mantenedor antes do merge

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar o chunk como `done` em `docs/breakdown/graph.json`, gerando com `docs/breakdown/render.py` (PR 6).
