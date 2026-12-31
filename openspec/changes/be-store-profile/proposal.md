# Proposal

Chunk: `be-store-profile` (`docs/breakdown/chunks/28-be-store-profile.md`).
Requisitos do PRD: LOJ-01 (criação da loja) e LOJ-02. Mantém SEG-01, SEG-02 e NF-09.

## Why

Uma conta já existe, entra e envia imagens, mas não consegue criar uma loja. As lojas do ambiente local são fixas no código. Cardápio, horários, pedidos reais e administração esperam por esta parte.

## What Changes

- Criação da loja com nome e link. Quem cria vira dono, na mesma transação.
- Consulta e edição do perfil: nome, link, cor, logo, capa e WhatsApp.
- Link único em toda a plataforma, com nomes reservados. Pode mudar, e o antigo continua da loja e aponta para o novo.
- Edição sobre uma versão antiga é recusada, em vez de apagar a mudança de outra tela.
- Até 5 lojas por conta e até 5 links por loja, contando os antigos.
- Consulta pública de uma loja pelo link, para o site.
- `GET /account` passa a trazer o nome de cada loja, como o contrato já exige.
- Contrato `0.2.0`: **BREAKING** `version` obrigatório ao salvar o perfil; `profileVersion` na loja; códigos `STORE_LIMIT_REACHED` e `SLUG_LIMIT_REACHED`. Nenhum cliente salva o perfil ainda.
- No ambiente local, uma conta de exemplo é dona de Brasa 27 e Massa da Praça, criadas na subida. `TemporaryStoreOwners` sai.
- ADR 0018.

São cinco PRs empilhados: plano e ADR; criação da loja e lojas de exemplo; perfil; consulta pública; arquivamento.

### Fora do escopo

| O que | Chunk |
|---|---|
| Horários, pausa, entrega, retirada e endereço | `be-store-settings` |
| Chave Pix | `be-payments` |
| Site lendo a loja do backend e redirecionando o link antigo | `bff-storefront` |
| Painel criando e editando a loja pelo BFF | `bff-panel-config` |
| Telas | `web-store-identity`, `web-onboarding` |
| Bloquear loja | `be-admin` |
| Apagar loja, e o destino dos links dela | `be-privacy` |

## Capabilities

### New Capabilities

- `store-profile`: criação, link, marca, contato, edição e consulta pública de uma loja.

### Modified Capabilities

- `accounts`: a consulta da conta traz o nome de cada loja.
- `store-access`: a consulta pública pelo link entra na lista de rotas públicas, e uma conta nova não recebe mais as lojas de exemplo.
- `backend-runtime`: o endereço público do site passa a servir imagens e links.
- `local-environment`: lojas de exemplo e conta que é dona delas.

## Impact

- Novo módulo `:backend:stores`; `backend/app`, `backend/common`, `backend/accounts` e `backend/media`.
- `shared/`: a lista de links reservados, conferida também pelo BFF.
- `api-contract/` e a lista de códigos do BFF.
- `MENULABS_MEDIA_PUBLIC_URL` passa a se chamar `MENULABS_STOREFRONT_URL`. Nada foi publicado, então ninguém precisa migrar.
- Nenhuma dependência nova.
