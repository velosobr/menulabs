# Tasks

## 1. Regra de preço em TypeScript (PR 1)

- [x] 1.1 Criar `rules-ts/` com a regra de preço, com os casos de `product-price.json` antes; verificar que cada caso roda como teste
- [x] 1.2 Incluir a pasta no mapa de áreas, nas licenças e na documentação; verificar com o teste do mapa
- [x] 1.3 Provar os testes com erros propositais; verificar que cada um faz a verificação falhar
- [x] 1.4 Produzir o entregável: resultado da tabela de exemplos nas duas linguagens; verificar que o CI passou

## 2. Página do produto sem animação (PR 2)

- [ ] 2.1 Criar a página com tamanho, acompanhamentos e preço inicial, com testes antes; verificar HTML malicioso, idioma falso, 404 e vazamento de dados
- [ ] 2.2 Atualizar preço, contador e limite no navegador, com testes no Chrome antes; verificar que o texto do servidor não muda ao carregar o script
- [ ] 2.3 Verificar no Chrome acessibilidade, política de segurança, fonte em 200%, teclado e página sem JavaScript
- [ ] 2.4 Provar os testes com erros propositais; verificar que cada um faz a verificação falhar
- [ ] 2.5 Produzir o entregável: prints comparados com o design; verificar que o CI passou

## 3. Copo animado (PR 3)

- [ ] 3.1 Desenhar o copo e os acompanhamentos no HTML, só em loja com a animação ligada, com testes antes
- [ ] 3.2 Fazer cada escolha cair no copo, com testes no Chrome antes; verificar toque durante o movimento, retirada durante a queda, redução de movimento e script que não chega
- [ ] 3.3 Comparar os dois modos no Chrome; verificar mesmas opções, mesmo preço a cada passo e nenhum arquivo da animação na loja que a desligou
- [ ] 3.4 Limitar a animação a 10 KB e medir os dois modos em 4G simulado; verificar que o CI falha acima do limite
- [ ] 3.5 Provar os testes com erros propositais; verificar que cada um faz a verificação falhar
- [ ] 3.6 Produzir o entregável: gravação no Chrome e tabela de 4G simulado; verificar a aprovação do desenho novo e que o CI passou

## 4. Medição no celular e decisão (PR 4)

- [ ] 4.1 Criar o comando que mede no celular conectado; verificar que ele repete as medidas
- [ ] 4.2 Comparar SVG e Canvas no celular, com o copo cheio, e experimentar pilha de hambúrguer e divisão de pizza; verificar quadros perdidos
- [ ] 4.3 Escrever o ADR 0013 e atualizar o `CONTRIBUTING.md` e o breakdown; verificar os links
- [ ] 4.4 Produzir o entregável: vídeo do copo sendo montado no celular real e tabela com as medições, com e sem animação; verificar que o CI passou

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar só este chunk como `done` em `docs/breakdown/graph.json` (PR 5).
