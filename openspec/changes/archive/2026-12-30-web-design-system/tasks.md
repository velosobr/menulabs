# Tasks

## 1. Plano (PR 1)

- [x] 1.1 Escrever a proposta, a especificação, o design e o ADR 16; verificar com `openspec validate web-design-system --strict`

## 2. Textos e tema escuro (PR 2)

- [x] 2.1 Levar os textos que existem para `src/core/texts/pt-BR/`; verificar que as telas mostram o mesmo de antes
- [x] 2.2 Recusar texto fora da pasta e tradução incompleta; verificar com um erro proposital de cada
- [x] 2.3 Ligar o tema escuro e o logo de cada tema; verificar as páginas publicadas no claro e no escuro
- [x] 2.4 Produzir o entregável: prints das páginas nos dois temas e log dos erros propositais; verificar que o CI passou

## 3. Catálogo, medidas e botões (PR 3)

- [x] 3.1 Criar o catálogo fora do painel publicado; verificar que o build publicado não tem nada dele
- [x] 3.2 Criar botões, ícones e etiquetas, com testes; verificar o envio em andamento
- [x] 3.3 Medir contraste, nome, foco, toque, largura e corte em cada seção; verificar cada medida com uma página errada de propósito
- [x] 3.4 Exigir que todo componente esteja no catálogo; verificar com um componente esquecido
- [x] 3.5 Produzir o entregável: prints no celular e no computador, claro e escuro, ao lado do design; verificar que o CI passou

## 4. Campos e formulários (PR 4)

- [x] 4.1 Criar os campos, com testes; verificar nome, ajuda e erro lidos juntos, e o valor em centavos
- [x] 4.2 Criar o formulário; verificar que o foco vai para o primeiro erro
- [x] 4.3 Produzir o entregável: prints ao lado do design; verificar que o CI passou

## 5. Escolhas e conteúdo (PR 5)

- [x] 5.1 Criar filtros, alternador, opção, chave e quantidade, com testes; verificar papel, nome, estado e teclado
- [x] 5.2 Criar seção, linha, miniatura e resumo, com testes; verificar nomes longos
- [x] 5.3 Produzir o entregável: prints ao lado do design; verificar que o CI passou

## 6. Avisos e diálogos (PR 6)

- [x] 6.1 Criar aviso fixo, aviso rápido, situação de tela inteira e carregando, com testes; verificar o que o leitor de tela anuncia
- [x] 6.2 Criar diálogo e folha; verificar no Chrome foco, Esc e a volta do foco
- [x] 6.3 Trocar as partes próprias das páginas de erro pelos componentes; verificar que os testes delas continuam passando
- [x] 6.4 Produzir o entregável: prints ao lado do design; verificar que o CI passou

## 7. Navegação e layouts (PR 7)

- [x] 7.1 Criar abas, topo, situação da loja, barra de ação, lista e detalhe, duas colunas e página sem abas; verificar as três larguras, a letra ampliada e o formulário que continua preenchido quando a janela muda
- [x] 7.2 Atualizar `CONTRIBUTING.md` e o arquivo do chunk; verificar os comandos
- [x] 7.3 Produzir o entregável: prints do catálogo completo no celular e no computador, claro e escuro, ao lado do design, e relatório de acessibilidade; verificar que o CI passou

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar o chunk como `done` em `docs/breakdown/graph.json` (PR 8).
