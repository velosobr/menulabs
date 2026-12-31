# Tasks

## 1. Situação da loja (PR 2)

- [x] 1.1 Levar situação, horários e entrega ao modelo da página, com teste que lê os exemplos do contrato; verificar com `:bff:test`
- [x] 1.2 Calcular a hora de fechar, com testes antes; verificar madrugada, intervalos que se encostam e loja que não fecha
- [x] 1.3 Mostrar situação, taxa, mínimo e avisos, com testes antes; verificar aberta, fechada, sem próxima abertura e pausada
- [x] 1.4 Provar os testes com erros propositais, inclusive loja fechada mostrada como aberta; verificar que cada um faz a verificação falhar
- [x] 1.5 Produzir o entregável: prints da loja aberta, fechada e pausada, no celular e no computador; verificar que o CI passou

## 2. Produtos (PR 3)

- [x] 2.1 Calcular preço "a partir de" e esgotado pela regra de `:shared`, com testes antes; verificar grupo obrigatório impossível
- [x] 2.2 Mostrar destaque, esgotado e cardápio vazio, com testes antes; verificar os cenários de `menu-highlight`
- [x] 2.3 Provar os testes com erros propositais, inclusive esgotado que pode ser pedido; verificar que cada um faz a verificação falhar
- [x] 2.4 Produzir o entregável: prints de destaque, esgotado e vazio, comparados com o design; verificar que o CI passou

## 3. Fotos (PR 4)

- [x] 3.1 Guardar as fotos de exemplo e servi-las só no BFF de teste; verificar licença, peso e que não vão para o jar
- [x] 3.2 Escolher tamanho e ordem de carga, com testes no Chrome antes; verificar que as fotos do fim não são baixadas
- [x] 3.3 Medir no CI uma loja com capa e 50 produtos ou mais; verificar o limite de 3 s
- [x] 3.4 Provar os testes com foto pesada e com página que passa de 3 s; verificar que cada um faz a verificação falhar
- [x] 3.5 Produzir o entregável: prints com e sem fotos e relatório de tempo do CI; verificar que o CI passou

## 4. Prévia do link (PR 5)

- [x] 4.1 Acrescentar os metadados, com testes antes; verificar com logo, só com capa, sem imagem, com HTML malicioso e na página de erro
- [x] 4.2 Provar os testes com erros propositais, inclusive prévia sem nome; verificar que cada um faz a verificação falhar
- [x] 4.3 Produzir o entregável: print dos metadados das três situações; verificar que o CI passou

## 5. Página que se atualiza (PR 6)

- [x] 5.1 Responder 304 quando nada mudou, com testes antes; verificar que a página comprimida continua assim
- [x] 5.2 Trocar no navegador só o que mudou, com testes no Chrome antes; verificar foco, rolagem, página escondida, falha e volta à página
- [x] 5.3 Provar os testes com erros propositais; verificar que cada um faz a verificação falhar
- [x] 5.4 Atualizar o CONTRIBUTING; verificar os links
- [x] 5.5 Produzir o entregável: vídeo ou prints da loja que fecha com a página aberta; verificar que o CI passou

## 6. Alergênicos (PR 7)

- [x] 6.1 Mostrar os alergênicos no cartão, com testes antes; verificar texto longo e em 200%
- [ ] 6.2 Produzir o entregável: prints no celular e no computador, com a aprovação do mantenedor antes do merge

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar o chunk como `done` em `docs/breakdown/graph.json`, gerando com `docs/breakdown/render.py` (PR 8).
