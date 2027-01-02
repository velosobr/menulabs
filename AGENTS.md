# MenuLabs

Delivery white label, barato, completo e open source para pequenos negócios de comida. A primeira loja do piloto é o Açaí do Brunão.

Planejamento: openspec

## Onde está cada coisa

- `docs/breakdown/OVERVIEW.md`: mapa do projeto, stack, ondas e regras. Leia antes de qualquer chunk.
- `docs/breakdown/chunks/NN-<id>.md`: escopo, dependências e entregável de cada chunk.
- `docs/breakdown/graph.json`: fonte dos chunks e dependências. `graph.html` é gerado; não edite à mão.
- `docs/decisions/`: ADRs, criados com `/architecture-decision-record`.
- `openspec/`: propostas, especificações e tarefas de cada mudança.
- `PRD.md`: visão e requisitos. Use os IDs (ex.: `PED-03`) em issues, testes e mudanças.

## Regras

- Trabalhe um chunk por vez e fique dentro do escopo dele.
- Todo PR traz o entregável descrito no arquivo do chunk: print, vídeo, log, Swagger ou equivalente.
- Nenhum chunk de funcionalidade começa antes de `m0-gate`.
- Código, commits e README principal em inglês. Documentos de planejamento em português.
