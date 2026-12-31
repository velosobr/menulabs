# Proposal

Chunk: `be-catalog` (`docs/breakdown/chunks/52-be-catalog.md`).
Requisitos do PRD: CAR-01, CAR-02, CAR-03, CAR-05, CAR-06 e CAR-09. Mantém SEG-01, SEG-02 e NF-09.

## Why

Uma loja já existe, com marca e link, mas não tem o que vender: o ambiente local vende os mesmos quatro produtos fixos em toda loja, e fora dele todo pedido é recusado. Pedidos completos, site e painel esperam pelo cardápio de cada loja.

## What Changes

- Categorias: criar, renomear, apagar a vazia e reordenar.
- Produtos com foto, descrição, alergênicos, preço ou tamanhos, e grupos de opções com mínimo, máximo, inclusos e preço adicional.
- Edição sobre uma versão antiga é recusada, em vez de apagar a mudança de outra tela.
- Esgotado em produto, tamanho ou opção, vários de uma vez, sem derrubar a edição aberta em outra tela.
- No máximo um destaque por categoria, garantido pelo banco.
- Leitura pública do cardápio, para o site.
- O pedido passa a ler nome, preço e disponibilidade do cardápio da própria loja. `TemporaryMenuConfig` sai do backend.
- Brasa 27 e Massa da Praça nascem, no ambiente local, com o mesmo cardápio que o site mostra.
- Contrato: código `MENU_LIMIT_REACHED`, e os limites e o sentido da versão do produto por escrito. Só acréscimos.
- ADR 0022.

São cinco PRs empilhados: plano e ADR; categorias e criação de produto; edição, esgotado, destaque e ordem; pedido e site lendo o cardápio; arquivamento.

### Fora do escopo

| O que | Chunk |
|---|---|
| Envio e tratamento da foto | `be-media`, pronto |
| Horários, entrega, retirada e pagamento aceito. Até lá, uma configuração temporária: só o ambiente local aceita pedidos | `be-store-settings` |
| Pedido com tamanho, opções e observação | `be-orders` |
| Site lendo o cardápio do backend | `bff-storefront` |
| Painel editando o cardápio pelo BFF | `bff-panel-config` |
| Telas | `web-menu-list`, `web-product-editor`, `web-option-groups`, `app-availability` |
| Desenho da montagem (`assemblyTemplate`, `assemblyRole`, `drawing`) | `site-assembly-animated`, no M3 |
| Apagar o cardápio de uma loja excluída | `be-privacy` |

## Capabilities

### New Capabilities

- `store-menu`: categorias, produtos, opções, esgotado, ordem, limites e consulta do cardápio de uma loja.

### Modified Capabilities

- `menu-highlight`: a troca do destaque vale também com edições simultâneas.
- `order-placement`: os preços vêm do cardápio da loja que recebe o pedido.
- `store-access`: a consulta pública do cardápio entra na lista de rotas públicas.
- `local-environment`: as lojas de exemplo trazem cardápio.

## Impact

- Novo módulo `:backend:catalog`; `backend/app`, `backend/common`, `backend/orders` e uma rota pública em `backend/accounts`.
- `StoreMenus`, em `:common`, passa a receber os produtos pedidos e deixa de trazer as configurações da loja, que ganham uma interface própria.
- `api-contract/` e a lista de códigos do BFF.
- Um teste do ambiente local, no BFF, compara os dois cardápios. Nenhum outro código do BFF muda.
- Nenhuma dependência nova.
