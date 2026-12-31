# Tasks

## 1. Página do produto com foto (PR 2)

- [x] 1.1 Abrir a página de todo produto a partir do cardápio, sem `StoreProducts`, com testes antes; verificar com `:bff:test`
- [x] 1.2 Mostrar foto e alergênicos no layout do design, com testes no Chrome antes; verificar produto sem foto, foto que falha e letra em 200%
- [x] 1.3 Mostrar tamanho e opção esgotados e escolher o tamanho inicial, com testes antes; verificar primeiro tamanho esgotado e tamanho que não pode ser completado
- [x] 1.4 Medir no CI a página do produto com foto; verificar o limite de 3 s
- [x] 1.5 Provar os testes com erros propositais, inclusive página que passa de 3 s; verificar que cada um faz a verificação falhar
- [x] 1.6 Produzir o entregável: prints dos quatro ramos, comparados com o design, e tempo do CI; verificar que o CI passou

## 2. Montagem completa (PR 3)

- [x] 2.1 Calcular em `rules-ts/` o preço do que já foi escolhido, com testes antes; verificar contra a tabela de exemplos
- [x] 2.2 Mudar regra, contador e limite com o tamanho, com testes antes; verificar escolhas acima do novo limite e a página sem script
- [x] 2.3 Montar grupos obrigatórios e repetidos, com erros junto do grupo, com testes antes; verificar teclado, foco e acessibilidade
- [x] 2.4 Acrescentar observação, quantidade e o item pronto, com testes antes; verificar o item contra o contrato
- [x] 2.5 Fazer no Chrome cada escolha da tabela de exemplos; verificar preço e recusa
- [x] 2.6 Provar os testes com erros propositais: obrigatório pulado, máximo ultrapassado, opção esgotada que pode ser escolhida, limite que não muda com o tamanho e preço diferente do Kotlin; verificar que cada um faz a verificação falhar
- [x] 2.7 Atualizar o CONTRIBUTING; verificar os comandos
- [ ] 2.8 Produzir o entregável: vídeo no celular com produtos dos quatro ramos e prints comparados com o design; verificar que o CI passou

## 3. Mudanças durante a montagem (PR 4)

- [x] 3.1 Reler a página do produto e devolver as escolhas, com testes no Chrome antes; verificar opção, tamanho e produto que esgotam
- [x] 3.2 Mostrar os avisos de escolha perdida e de loja fechada, com testes antes; verificar leitor de tela, foco e posição
- [x] 3.3 Provar os testes com erros propositais, inclusive escolha perdida sem aviso; verificar que cada um faz a verificação falhar
- [ ] 3.4 Produzir o entregável: prints de cada aviso, com a aprovação do mantenedor antes do merge

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar o chunk como `done` em `docs/breakdown/graph.json`, gerando com `docs/breakdown/render.py` (PR 5).
