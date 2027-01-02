# Spec Delta

## MODIFIED Requirements

### Requirement: Endereço no mapa
Em uma entrega com endereço, o app SHALL abrir o mapa nesse endereço: no Android, no aplicativo de mapas; no computador, no navegador. A busca SHALL levar a cidade e o estado da loja, quando o app os conhece.

#### Scenario: Android sem aplicativo de mapas
- **WHEN** nenhum aplicativo abre o endereço
- **THEN** o mapa abre no navegador

#### Scenario: Retirada ou endereço apagado
- **WHEN** o pedido não tem endereço
- **THEN** o botão do mapa não aparece

#### Scenario: Rua que existe em várias cidades
- **WHEN** a loja informa a cidade
- **THEN** a busca a inclui

#### Scenario: Loja sem endereço
- **WHEN** a loja não informa a cidade, ou o app ainda não a leu
- **THEN** o mapa abre só com o endereço do pedido
