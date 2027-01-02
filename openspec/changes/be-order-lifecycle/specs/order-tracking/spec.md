# Spec Delta

## ADDED Requirements

### Requirement: Motivo na consulta pública
A consulta pública SHALL trazer o motivo da lista quando o pedido foi recusado ou cancelado. Ela MUST NOT trazer o texto escrito pela loja nem quem fez a mudança.

#### Scenario: Pedido recusado
- **WHEN** alguém consulta um pedido recusado por falta de item
- **THEN** a resposta traz `REJECTED` e `ITEM_UNAVAILABLE`

#### Scenario: Motivo escrito
- **WHEN** a loja cancelou com `OTHER` e um texto
- **THEN** a resposta traz `OTHER`, sem o texto

#### Scenario: Pedido em andamento
- **WHEN** o pedido não foi recusado nem cancelado
- **THEN** o motivo vem vazio
