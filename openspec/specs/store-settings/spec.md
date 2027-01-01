# store-settings Specification

## Purpose

Permite que a loja diga quando abre, pare de receber pedidos com um toque e defina entrega, retirada, taxas, pedido mínimo e endereço.

## Requirements

### Requirement: Horários da semana
A dona SHALL substituir os horários da semana em uma só operação, com até 50 intervalos no horário local da loja. Uma recusa MUST NOT mudar nada.

#### Scenario: Horários salvos
- **WHEN** a dona envia sexta de 18:00 a 02:00 e sábado de 11:00 a 23:00
- **THEN** a resposta traz os dois intervalos e se a loja está aberta agora

#### Scenario: Intervalos sobrepostos
- **WHEN** um intervalo se sobrepõe a outro, inclusive de domingo para segunda
- **THEN** a resposta é 400, com `VALIDATION_FAILED` e o intervalo

#### Scenario: Sem horários
- **WHEN** a dona envia a lista vazia
- **THEN** a loja fica fechada, sem próxima abertura

### Requirement: Pausa com um toque
A dona SHALL pausar e retomar a loja informando o estado desejado, sem informar versão. Pausar MUST NOT mudar a versão de nenhum outro ajuste.

#### Scenario: Pausa durante uma edição
- **GIVEN** uma tela com a marca, os horários ou a entrega em edição
- **WHEN** a loja é pausada em outra tela, e a edição é salva depois
- **THEN** a edição é aceita, e a loja continua pausada

#### Scenario: Pausa repetida
- **WHEN** a dona pausa uma loja já pausada
- **THEN** a resposta é a mesma

#### Scenario: Corpo sem o estado
- **WHEN** a requisição não diz se é para pausar ou retomar
- **THEN** a resposta é 400, e a loja continua como estava

### Requirement: Entrega e retirada
A dona SHALL definir, em uma só operação, entrega com taxa fixa, por bairro ou sem entrega, retirada, pedido mínimo e endereço. Uma recusa MUST NOT mudar nada.

#### Scenario: Taxa por bairro
- **WHEN** a dona envia dois bairros com taxas diferentes
- **THEN** a resposta traz cada bairro com a sua taxa, na ordem enviada

#### Scenario: Retirada sem endereço
- **WHEN** a dona liga a retirada sem informar o endereço
- **THEN** a resposta é 400, com o campo do endereço

#### Scenario: Sem entrega nem retirada
- **WHEN** a dona desliga as duas
- **THEN** o ajuste é salvo, e a loja não aceita pedidos

### Requirement: Bairros da loja
Cada bairro SHALL ter um identificador criado pelo painel, um nome e uma taxa, que pode ser zero. Uma loja SHALL ter de 1 a 200 bairros quando cobra por bairro, sem identificador nem nome repetido.

#### Scenario: Nome repetido
- **WHEN** a dona envia "Centro" e " centro "
- **THEN** a resposta é 400, com o segundo nome

#### Scenario: Mesmo identificador em duas lojas
- **WHEN** duas lojas usam o mesmo identificador para bairros diferentes
- **THEN** cada uma mantém o seu nome e a sua taxa

### Requirement: Uma versão para cada ajuste
Horários e entrega SHALL ter cada um a sua versão, que cresce a cada mudança, e uma edição SHALL informar a versão que a tela mostrava.

#### Scenario: Edição sobre versão antiga
- **WHEN** duas telas abertas na mesma versão salvam o mesmo ajuste
- **THEN** a primeira é aceita, e a segunda recebe 409, com `EDIT_CONFLICT`, sem mudar nada

#### Scenario: Ajustes diferentes ao mesmo tempo
- **WHEN** uma tela salva os horários e outra salva a entrega
- **THEN** as duas são aceitas

#### Scenario: Edições simultâneas
- **WHEN** várias edições da mesma versão chegam ao mesmo tempo
- **THEN** só uma é aceita

### Requirement: Ajustes sem dado pessoal nos registros
O endereço da loja MUST NOT aparecer em logs, métricas nem rastreamento, também quando a edição é recusada.

#### Scenario: Endereço recusado
- **WHEN** uma edição com endereço é recusada
- **THEN** nenhum registro traz a rua nem o número
