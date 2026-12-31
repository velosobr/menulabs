# Spec Delta

## ADDED Requirements

### Requirement: Próxima abertura
Uma loja fechada pelo horário SHALL informar o instante da próxima abertura. Aberta, pausada ou sem horários, ela SHALL informar que não há.

#### Scenario: Depois do último intervalo da semana
- **GIVEN** uma loja que só abre às sextas, às 18:00
- **WHEN** é sábado
- **THEN** a próxima abertura é na sexta seguinte, às 18:00

#### Scenario: Loja pausada
- **WHEN** a loja está pausada
- **THEN** não há próxima abertura

### Requirement: Mudança do relógio
No dia em que o relógio muda, um horário que não existe SHALL valer no instante da mudança, e um que se repete SHALL valer na primeira vez.

#### Scenario: Abertura na hora que não existe
- **GIVEN** uma loja que abre às 01:30, em um dia em que o relógio passa de 01:00 para 02:00
- **WHEN** o relógio muda
- **THEN** a loja abre

#### Scenario: Fechamento na hora que se repete
- **GIVEN** uma loja que fecha às 01:30, em um dia em que o relógio volta de 02:00 para 01:00
- **WHEN** o relógio mostra 01:15 pela segunda vez
- **THEN** a loja continua fechada

### Requirement: Mudança do fuso da loja
Os horários SHALL ser locais. Se o fuso da loja mudar, os mesmos horários SHALL valer no fuso novo.

#### Scenario: Loja em outro fuso
- **GIVEN** uma loja que abre às 18:00
- **WHEN** o fuso dela muda
- **THEN** ela passa a abrir às 18:00 do fuso novo
