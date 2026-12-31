# Tasks

## 0. Plano (PR 1)

- [x] 0.1 Escrever o ADR 0015; verificar os links e que nenhuma outra branch usa o número

## 1. Processamento (PR 2)

- [x] 1.1 Criar o módulo `:backend:media` e o leitor por conteúdo, com testes antes; verificar os três formatos, arquivo falso, formato não aceito e arquivo corrompido
- [x] 1.2 Limitar dimensões e memória, com testes antes; verificar imagem que explode e metadado que explode
- [x] 1.3 Gerar as versões em WebP com peso controlado, com testes antes; verificar larguras, proporção, transparência, posição e cores
- [x] 1.4 Verificar que nenhuma versão traz localização nem outro metadado
- [x] 1.5 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [x] 1.6 Produzir o entregável: tabela com o peso de cada versão, tempo e memória; verificar que o CI passou

## 2. Envio e armazenamento (PR 3)

- [x] 2.1 Criar as tabelas e as linhas de exemplo; verificar que os ataques entre lojas passam a cobri-las
- [x] 2.2 Criar o armazenamento em pasta atrás da interface e a configuração obrigatória, com testes antes; verificar a subida sem ela
- [x] 2.3 Criar o envio, com testes antes; verificar 201, 413, 422 e envio para outra loja
- [x] 2.4 Criar o limite por loja, com testes antes; verificar envios simultâneos no limite
- [x] 2.5 Criar a leitura pública no backend, com testes antes; verificar tipo, cache e 404
- [x] 2.6 Incluir o envio no teste de vazamento; verificar que nome do arquivo e localização não aparecem
- [x] 2.7 Configurar o volume no ambiente local; verificar envio, reinício e leitura no contêiner
- [x] 2.8 Provar os testes com erros propositais; verificar que cada um faz o build falhar
- [x] 2.9 Produzir o entregável: Swagger com uma foto aceita e um arquivo falso recusado; verificar que o CI passou

## 3. Entrega pelo BFF (PR 4)

- [ ] 3.1 Criar a rota pública no BFF, com testes antes; verificar tipo, cache, 404 e backend fora do ar
- [ ] 3.2 Fechar formatos e tamanho no contrato; verificar com `npm run check`
- [ ] 3.3 Enviar e ler uma foto no teste do ambiente local; verificar no CI, em x86_64
- [ ] 3.4 Provar os testes com erros propositais e atualizar CONTRIBUTING; verificar que cada erro faz o build falhar
- [ ] 3.5 Produzir o entregável: foto enviada ao backend e aberta pelo endereço do site; verificar que o CI passou

## 4. Uso e remoção (PR 5)

- [ ] 4.1 Criar `StoreImages` em `:common`, com testes antes; verificar imagem de outra loja, troca e dois usos
- [ ] 4.2 Criar a remoção a cada hora, com testes antes; verificar 24 horas, imagem em uso e falha ao apagar
- [ ] 4.3 Provar os testes com erros propositais, atualizar CONTRIBUTING e os chunks que recebem trabalho; verificar que cada erro faz o build falhar
- [ ] 4.4 Produzir o entregável: registro de uma imagem trocada, removida, e de outra em uso, mantida; verificar que o CI passou

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar só este chunk como `done` em `docs/breakdown/graph.json` (PR 6).
