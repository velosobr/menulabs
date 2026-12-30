# Tasks

## 1. Marca da loja (PR 1)

- [x] 1.1 Implementar as cores da loja em `:shared`, com os casos de `store-brand.json` antes; verificar que cada caso roda como teste
- [x] 1.2 Implementar o monograma, com os casos de `store-monogram.json` antes; verificar que cada caso roda como teste
- [x] 1.3 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [x] 1.4 Produzir o entregável: cores das lojas do design calculadas pela regra; verificar que são as aprovadas e que o CI passou

## 2. Estilo e scripts (PR 2)

- [x] 2.1 Criar `storefront/` com geração, limites de tamanho e verificação de tipos; verificar com `npm run check`
- [x] 2.2 Incluir os arquivos no BFF, com cache longo e compressão, com testes antes; verificar que a API e o canal não são comprimidos
- [x] 2.3 Gerar os arquivos na imagem Docker; verificar no ambiente completo, em outro projeto Compose
- [x] 2.4 Acrescentar a área ao CI, ao Dependabot e à documentação; verificar com o teste do mapa de áreas
- [x] 2.5 Produzir o entregável: tamanhos gerados e resposta da imagem; verificar que o CI passou

## 3. Base das páginas (PR 3)

- [x] 3.1 Criar textos, moeda e cores da página, com testes antes; verificar com um idioma falso e com cor de pouco contraste
- [x] 3.2 Criar as páginas de loja não encontrada e de falha, com testes antes; verificar que a API continua respondendo no formato do contrato
- [x] 3.3 Incluir a página que falha no teste de vazamento; verificar que ele acusa uma exceção registrada com dados
- [x] 3.4 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [x] 3.5 Produzir o entregável: prints das páginas de erro; verificar que o CI passou

## 4. Página da loja (PR 4)

- [x] 4.1 Criar a página com os componentes base, com testes antes; verificar HTML malicioso, cabeçalhos e fotos
- [x] 4.2 Incluir a página no teste de vazamento; verificar que ele acusa o endereço no log
- [x] 4.3 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [x] 4.4 Produzir o entregável: prints no celular e no computador, comparados com o design; verificar que o CI passou

## 5. Verificação no navegador (PR 5)

- [x] 5.1 Marcar a categoria visível e mostrar o ícone de foto que falhou, com testes no Chrome antes; verificar também sem JavaScript
- [x] 5.2 Verificar no Chrome acessibilidade, política de segurança, terceiros, teclado, fonte em 200% e HTML malicioso; verificar que rodam no CI
- [x] 5.3 Medir a página em 4G simulado e gerar o relatório; verificar o limite de 3 s
- [x] 5.4 Provar os testes com erros propositais; verificar que cada um faz a verificação falhar
- [x] 5.5 Escrever o ADR 0011 e atualizar README, CONTRIBUTING e breakdown; verificar os links
- [x] 5.6 Produzir o entregável: prints com a marca de lojas fictícias e relatório de desempenho; verificar que o CI passou

## Workflow follow-up

- Arquivar a mudança e marcar o chunk como `done` em `docs/breakdown/graph.json`, com o próximo como `next` (PR 6).
