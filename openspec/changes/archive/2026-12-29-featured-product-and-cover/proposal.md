## Why

O design aprovado traz três dados que o contrato da API ainda não tem: o produto em destaque, a foto de capa da loja e o endereço de retirada na página de acompanhamento.

## What Changes

- **Destaque (CAR-09):** a loja escolhe no máximo um produto por categoria, que aparece primeiro e maior.
- **Foto de capa (LOJ-02):** imagem opcional no topo do site. Sem ela, o topo usa a cor da loja.
- **Retirada (PED-05):** o acompanhamento mostra o endereço da loja quando o cliente vai buscar.
- Chunk: `design-direction`.

## Fora do escopo

- Gravar destaque e capa: `be-catalog`, `be-store-profile` e `be-media`.
- Telas: `site-menu`, `site-tracking`, `web-product-editor` e `web-store-identity`.

## Capabilities

### New Capabilities

- `menu-highlight`: regras do produto em destaque.

### Modified Capabilities

- `store-branding`: foto de capa.
- `client-api-contract`: endereço de retirada no acompanhamento.

## Impact

- `api-contract/`: campos novos, exemplos e testes. Nenhum campo sai nem muda de sentido.
- `docs/domain/rules.md`: já traz as regras do destaque e da capa.
