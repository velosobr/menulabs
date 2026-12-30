## ADDED Requirements

### Requirement: Foto de capa
A loja SHALL poder ter uma foto de capa no topo do site, e a ausência dela MUST NOT deixar espaço vazio.

#### Scenario: Loja sem capa
- **WHEN** a loja não enviou uma foto de capa
- **THEN** o topo usa a cor da loja

#### Scenario: Capa que não carrega
- **WHEN** a foto de capa falha ao carregar
- **THEN** o topo usa a cor da loja, e o restante da página não muda de lugar
