# store-availability Specification

## Purpose

Define quando uma loja aceita pedidos, considerando horário, fuso e pausa manual.

## Requirements

### Requirement: Loja aberta pelo horário
A loja SHALL estar aberta quando não estiver pausada e a hora local do seu fuso estiver em um dos intervalos semanais, com o início incluído e o fim excluído.

#### Scenario: Instante do fechamento
- **GIVEN** um intervalo de 18:00 a 23:00
- **WHEN** são 23:00 no fuso da loja
- **THEN** a loja está fechada

#### Scenario: Sem horários
- **WHEN** a loja não cadastrou horários
- **THEN** ela está fechada

### Requirement: Intervalo que passa da meia-noite
Um intervalo com fim menor ou igual ao início SHALL terminar no dia seguinte.

#### Scenario: Madrugada
- **GIVEN** um intervalo de sexta, de 18:00 a 02:00
- **WHEN** é 01:30 de sábado no fuso da loja
- **THEN** a loja está aberta

### Requirement: Intervalos sem sobreposição
O sistema SHALL recusar intervalos sobrepostos, inclusive com o dia seguinte, e aceitar intervalos que apenas se encostam.

#### Scenario: Madrugada sobre o dia seguinte
- **WHEN** a loja cadastra sexta de 18:00 a 02:00 e sábado de 01:00 a 10:00
- **THEN** o cadastro é recusado

### Requirement: Pausa manual
A pausa SHALL prevalecer sobre o horário até a loja retomar. Retomar fora do horário MUST NOT abrir a loja.

#### Scenario: Pausa no horário
- **WHEN** a loja está pausada dentro do horário
- **THEN** novos pedidos são recusados com `STORE_PAUSED`

### Requirement: Pedido com a loja fechada
O sistema SHALL avaliar a abertura no instante em que o servidor recebe o pedido e, se fechada, recusar com `STORE_CLOSED` e a próxima abertura, se houver.

#### Scenario: Loja fecha durante a montagem
- **GIVEN** um carrinho montado com a loja aberta
- **WHEN** o cliente envia depois do fechamento
- **THEN** o pedido é recusado e o carrinho, preservado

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
