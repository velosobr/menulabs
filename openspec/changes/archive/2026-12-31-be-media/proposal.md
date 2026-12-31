# Proposal

Chunk: `be-media` (`docs/breakdown/chunks/15-be-media.md`).
Requisitos do PRD: SEG-06. Prepara NF-01 com fotos.

## Why

Logo, capa e foto de produto dependem de um envio que ainda não existe. Aceitar arquivos de terceiros é uma das entradas mais atacadas de um sistema, e uma foto de celular tem de 3 a 5 MB e traz o endereço de quem a tirou. O site tem cerca de 1,5 s de folga para carregar fotos.

## What Changes

- Envio de JPEG, PNG e WebP, com limite de 15 MB e de 50 milhões de pixels. O conteúdo decide o formato, não o nome.
- Cada imagem é redesenhada em até quatro larguras, em WebP, sem nenhum metadado, com peso controlado. O arquivo original não é guardado.
- Armazenamento atrás de uma interface, em uma pasta no ambiente local.
- Entrega pública pelo BFF, no mesmo endereço do site, sem o identificador da loja.
- Limite de 300 imagens por loja.
- Interface para os módulos dizerem quais imagens usam. Uma imagem sem uso há 24 horas é removida.
- ADR 0015.

São seis PRs empilhados: plano e ADR; processamento; envio e armazenamento; entrega pelo BFF; uso e remoção; arquivamento.

### Fora do escopo

| O que | Chunk |
|---|---|
| Envio pelo BFF, com a sessão da pessoa | `bff-panel-config` |
| Telas de envio | `web-product-editor`, `web-store-identity` |
| Ligar imagem a logo, capa e produto | `be-store-profile`, `be-catalog` |
| Armazenamento publicado | `deploy` |
| Medir as páginas com fotos | `site-menu`, `site-assembly` |
| Apagar as imagens de uma loja excluída | `be-privacy` |

## Capabilities

### New Capabilities

- `store-images`: envio, validação, versões, entrega, limite e remoção das imagens de uma loja.

### Modified Capabilities

- `store-access`: a leitura de uma imagem entra na lista de rotas públicas.
- `backend-runtime`: pasta e endereço público das imagens obrigatórios na subida.

## Impact

- Novo módulo `:backend:media`; `backend/app`, `backend/common` e `backend/accounts`.
- BFF: uma rota pública de leitura.
- `api-contract/`: textos com os formatos e o tamanho, e o exemplo de imagem. Nenhum campo muda.
- `compose.yaml` e `backend/Dockerfile`: um volume para as imagens.
- Dependências novas, gratuitas: TwelveMonkeys, que lê WebP em Java, e `webp-imageio`, que grava WebP com a biblioteca do Google.
