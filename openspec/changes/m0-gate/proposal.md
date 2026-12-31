# Proposal

Chunk: `m0-gate` (`docs/breakdown/chunks/25-m0-gate.md`).
Requisitos do PRD: NF-01, NF-02 e NF-03, como critério de saída do M0.

## Why

Cada trecho do pedido já foi provado sozinho: o site cria, o BFF avisa e o app mostra. Nada prova o caminho inteiro, e a página nunca foi medida em um celular real. Vinte e cinco chunks esperam essa prova para começar sem risco de refazer trabalho.

## What Changes

- Teste automático que envia o pedido pelo site, no Chrome, e o vê na tela do app. O CI o repete a cada mudança em qualquer parte do caminho.
- Medida do tempo entre o toque em "Enviar pedido" e o pedido na tela do app, com limite por pedido e limite para o tempo típico.
- Comando que mede as páginas da loja, do produto e do pedido em um celular Android conectado por cabo.
- Revisão das metas do PRD, dos ADRs do M0 e do grafo, a partir das medidas.

São quatro PRs empilhados: este plano; o teste; a medida no celular; e o vídeo com a revisão. Um último PR arquiva a mudança.

### Fora do escopo

| O que | Chunk |
|---|---|
| Medida no ambiente publicado | `pilot-readiness` |
| Pedido repetido depois de uma queda, com a mesma chave (PED-04) | `be-orders` |
| Medida da página com fotos reais | `site-menu`, `site-assembly` |
| Verificação completa com login e todas as telas | `release-e2e` |
| Painel web no caminho do pedido | `web-operations-integration` |

## Capabilities

### New Capabilities

- `order-journey`: o que se garante de um pedido, do envio no site até a tela do lojista.

### Modified Capabilities

- `storefront-pages`: a meta de tempo passa a ser medida também em um celular real.
- `change-gate`: o caminho do pedido é verificado quando qualquer parte dele muda.

## Impact

- `app/dashboard`: só o teste e a tarefa que o roda. `storefront/`: o envio usado pelos testes e o comando de medida. `.github/`.
- `PRD.md`, `CONTRIBUTING.md`, `docs/decisions/` e `docs/breakdown/`.
- Nenhuma tela muda. Nenhuma dependência nova.
