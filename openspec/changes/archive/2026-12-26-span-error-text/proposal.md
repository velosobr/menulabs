# Proposal

## Why

O OpenTelemetry copia a mensagem da exceção para o rastreamento. Uma exceção fora dos controllers, como a de um filtro, levava para lá os dados pessoais da mensagem, sem passar pela máscara do log. O problema foi achado no protótipo de `bff-scaffolding`.

## What Changes

- O rastreamento guarda que houve erro, sem o texto da exceção. O texto continua no log, mascarado.
- O teste de vazamento cobre uma exceção fora dos controllers.

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

- `log-privacy`: o rastreamento não guarda o texto de exceções.

## Impact

- `backend/app`, pacote `tracing`. O BFF terá a mesma proteção.
