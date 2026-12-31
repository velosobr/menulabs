# Spec Delta

## ADDED Requirements

### Requirement: Ajustes só de quem tem vínculo
Horários, pausa e entrega SHALL ser mudados só por quem tem vínculo com a loja.

#### Scenario: Ajustes de outra loja
- **WHEN** o dono de uma loja tenta mudar os horários, a pausa ou a entrega de outra
- **THEN** a resposta é 404, e nada muda
