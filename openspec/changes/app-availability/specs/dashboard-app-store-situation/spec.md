# Spec Delta

## Purpose

Define como o app mostra se a loja está aberta, pausada ou fechada, e como a equipe para e volta a receber pedidos sem se enganar sobre o que o cliente vê.

## ADDED Requirements

### Requirement: Situação da loja
O app SHALL dizer se a loja está aberta, pausada ou fechada, como o servidor informa, em todas as abas. Pausada prevalece sobre fechada. Antes da primeira resposta, MUST NOT dizer nenhuma.

#### Scenario: Fora do horário
- **WHEN** o servidor diz que a loja está fechada pelo horário
- **THEN** o app mostra "Loja fechada"

#### Scenario: Pausada fora do horário
- **WHEN** a loja está pausada e fora do horário
- **THEN** o app mostra "Loja pausada" e permite retomar

#### Scenario: Horário que termina com o app aberto
- **WHEN** a loja fecha pelo horário
- **THEN** o app mostra isso em até um minuto, sem ninguém tocar

#### Scenario: Motivo que o app não conhece
- **WHEN** o servidor diz que a loja não está aberta por um motivo novo
- **THEN** o app mostra "Loja fechada"

### Requirement: Pausar
Um toque em "Loja aberta" SHALL perguntar antes de pausar, com a quantidade de pedidos em aberto, que continuam. A pausa SHALL durar até alguém retomar, e a pergunta SHALL dizer isso.

#### Scenario: Pausa confirmada
- **WHEN** a pessoa confirma
- **THEN** a situação muda para pausada depois da resposta do servidor

#### Scenario: Desistência
- **WHEN** a pessoa toca em Voltar
- **THEN** nada é enviado

#### Scenario: Pausa feita em outro aparelho com a pergunta aberta
- **WHEN** a loja deixa de estar aberta com a pergunta na tela
- **THEN** a pergunta fecha

### Requirement: Retomar
Com a loja pausada, um aviso fixo SHALL aparecer na fila e em Esgotados, com "Retomar pedidos". Depois de retomar, o app SHALL mostrar a situação da resposta, e MUST NOT dizer que a loja abriu fora do horário.

#### Scenario: Retomada no horário
- **WHEN** a pessoa retoma dentro do horário
- **THEN** o app mostra "Loja aberta", e o aviso sai

#### Scenario: Retomada fora do horário
- **WHEN** a pessoa retoma fora do horário
- **THEN** o app mostra "Loja fechada" e diz quando ela abre

### Requirement: Pausa que falha
O app SHALL mostrar a pausa ou a retomada só depois de confirmada. Sem resposta, SHALL ler a loja antes de dizer que falhou.

#### Scenario: Resposta perdida
- **WHEN** a resposta se perde e a loja está como pedido
- **THEN** o app trata como feita

#### Scenario: Sem conexão
- **WHEN** não há conexão
- **THEN** pausar e retomar ficam desligados, também com a pergunta aberta

### Requirement: Loja fechada na fila
Sem pedidos em aberto e fora do horário, a fila SHALL dizer que a loja está fechada e quando abre, no fuso da loja.

#### Scenario: Abre amanhã
- **WHEN** a próxima abertura é no dia seguinte, às 18h
- **THEN** a fila diz "Abre amanhã às 18h."

#### Scenario: Aparelho em outro fuso
- **WHEN** o aparelho está em um fuso diferente do da loja
- **THEN** o dia e a hora são os da loja

#### Scenario: Loja sem horários
- **WHEN** não há próxima abertura
- **THEN** a fila não promete nenhuma

#### Scenario: Fechada com pedidos
- **WHEN** a loja fecha com pedidos em aberto
- **THEN** a fila continua como estava, e a situação no menu muda
