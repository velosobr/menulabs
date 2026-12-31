# Tasks

## 1. Caminho inteiro, do site ao app (PR 2)

- [ ] 1.1 Separar o envio do pedido pelo Chrome, usado também por `test:local-order`; verificar que esse teste continua passando
- [ ] 1.2 Testar pedido, toque duplo e duas lojas, com o app e o site reais; verificar que passa no ambiente completo e mostra o tempo de cada pedido
- [ ] 1.3 Testar pedidos enviados durante uma queda do app; verificar que todos aparecem uma vez
- [ ] 1.4 Rodar o teste no CI quando o app, o site, o BFF ou o backend mudam; verificar no próprio PR
- [ ] 1.5 Provar com erros propositais: pedido perdido, repetido, na loja errada, atraso acima de 5 s e aviso interno desligado; verificar que cada um faz o teste falhar pelo motivo certo
- [ ] 1.6 Atualizar `CONTRIBUTING.md`; verificar os comandos
- [ ] 1.7 Produzir o entregável: tabela dos tempos ao lado da meta; verificar que o CI passou

## 2. Celular Android real (PR 3)

- [ ] 2.1 Criar o comando de medida; verificar em um ensaio no emulador e na recusa de medir sem celular
- [ ] 2.2 Provar com erros propositais: página acima da meta e aba de outra pessoa aberta; verificar que o comando falha no primeiro e não toca na segunda
- [ ] 2.3 Medir as três páginas no celular conectado pelo mantenedor; verificar a tabela com modelo, versões e meta
- [ ] 2.4 Atualizar `CONTRIBUTING.md`; verificar o comando
- [ ] 2.5 Produzir o entregável: tabela de NF-01; verificar que o CI passou

## 3. Vídeo e revisão (PR 4)

- [ ] 3.1 Rever as metas NF-01 a NF-03 no PRD; verificar que cada uma cita a medida
- [ ] 3.2 Rever os 14 ADRs contra o código e as medidas; verificar que cada um tem resultado registrado
- [ ] 3.3 Rever o grafo e os chunks da onda 8; verificar que `graph.html` abre e a tabela de ondas confere com `graph.json`
- [ ] 3.4 Produzir o entregável: vídeo do pedido saindo do site e chegando ao painel, com as medidas ao lado das metas; verificar que o CI passou

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar o chunk como `done` em `docs/breakdown/graph.json` (PR 5).
