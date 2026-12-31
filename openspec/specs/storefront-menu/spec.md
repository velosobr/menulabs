# storefront-menu Specification

## Purpose

Define o que a página da loja informa sobre a situação da loja e de cada produto, e em quanto tempo uma mudança aparece para quem já está com ela aberta.

## Requirements

### Requirement: Situação da loja
A página SHALL dizer se a loja está aberta, fechada ou pausada, com texto e sem depender só da cor. As horas MUST estar no fuso da loja.

#### Scenario: Loja aberta
- **WHEN** a loja está aberta e fecha às 23:00
- **THEN** a página mostra "Aberto até 23h", sem aviso

#### Scenario: Horário que passa da meia-noite ou continua em outro intervalo
- **WHEN** o intervalo atual termina no dia seguinte, ou encosta em outro
- **THEN** a página mostra a hora em que a loja de fato fecha

#### Scenario: Loja que não fecha nas próximas 24 horas
- **WHEN** os intervalos seguidos cobrem pelo menos as próximas 24 horas
- **THEN** a página mostra só "Aberto"

#### Scenario: Loja fechada
- **WHEN** a loja está fechada e abre hoje às 18:00
- **THEN** a página mostra "Fechado" e o aviso "Abre hoje às 18h"

#### Scenario: Abertura em outro dia
- **WHEN** a próxima abertura é amanhã, em até seis dias ou depois disso
- **THEN** o aviso diz, nesta ordem, "amanhã", o dia da semana ou a data

#### Scenario: Loja fechada sem próxima abertura
- **WHEN** a loja está fechada e não há próxima abertura
- **THEN** o aviso diz que ela está fechada, sem prometer uma hora

#### Scenario: Loja pausada
- **WHEN** a loja está pausada
- **THEN** a página mostra "Pausado" e o aviso de que o envio volta quando a loja retomar

### Requirement: Cardápio com a loja fechada
Com a loja fechada ou pausada, o cliente SHALL poder ver o cardápio e escolher produtos como com ela aberta, e o aviso MUST dizer que o envio só acontece depois.

#### Scenario: Escolha com a loja fechada
- **WHEN** a loja está fechada ou pausada
- **THEN** cada produto disponível continua com o botão de escolher

### Requirement: Entrega e pedido mínimo
A página SHALL informar a taxa de entrega e o pedido mínimo.

#### Scenario: Taxa fixa
- **WHEN** a taxa é única
- **THEN** a página mostra o valor, ou "Entrega grátis" quando ele é zero

#### Scenario: Taxa por bairro
- **WHEN** a taxa muda com o bairro
- **THEN** a página mostra a menor, como "a partir de"

#### Scenario: Só retirada
- **WHEN** a loja não entrega
- **THEN** a página mostra "Só retirada", sem pedido mínimo

### Requirement: Produto esgotado
Um produto que não pode ser pedido SHALL aparecer com a marca "Esgotado" e sem o botão de escolher.

#### Scenario: Marcado pela loja
- **WHEN** a loja marcou o produto como esgotado
- **THEN** ele aparece com a marca, na posição dele e no tamanho comum

#### Scenario: Escolha obrigatória impossível
- **WHEN** todos os tamanhos esgotaram, ou um grupo obrigatório não pode mais ser preenchido
- **THEN** o produto aparece como esgotado

### Requirement: Preço no cardápio
O preço SHALL ser o menor valor pelo qual o produto pode ser pedido agora, com "A partir de" quando uma escolha puder aumentá-lo por tamanho ou por grupo obrigatório.

#### Scenario: Tamanhos com preços diferentes
- **WHEN** o menor tamanho disponível custa R$ 16,00 e o maior, R$ 26,00
- **THEN** a página mostra "A partir de R$ 16,00"

#### Scenario: Preço que vem de uma escolha obrigatória
- **WHEN** o produto custa zero e exige uma base de R$ 18,00 ou R$ 19,00
- **THEN** a página mostra "A partir de R$ 18,00"

#### Scenario: Só adicionais opcionais
- **WHEN** o produto tem um preço e nenhuma escolha obrigatória
- **THEN** a página mostra só o preço

### Requirement: Alergênicos no cardápio
O texto de alergênicos informado pela loja SHALL aparecer inteiro junto do produto.

#### Scenario: Produto com alergênicos
- **WHEN** a loja informou os alergênicos
- **THEN** o texto aparece como foi escrito, sem corte

#### Scenario: Produto sem a informação
- **WHEN** a loja não informou
- **THEN** a página não mostra nada e não afirma que o produto é livre de alergênicos

### Requirement: Cardápio vazio
Uma loja sem produtos SHALL mostrar que o cardápio está chegando, e uma categoria sem produtos MUST NOT aparecer.

#### Scenario: Loja recém-criada
- **WHEN** a loja não tem produtos
- **THEN** a página mostra "O cardápio está chegando", sem a navegação de categorias e sem o convite para montar o pedido

### Requirement: Mudança percebida com a página aberta
Com a página visível, uma mudança na situação da loja ou de um produto SHALL aparecer em até 60 segundos, e logo ao voltar para ela depois de 30 segundos ou mais. O cliente MUST NOT perder a posição na página nem o foco.

#### Scenario: Loja fecha com a página aberta
- **WHEN** a loja fecha enquanto o cliente lê o cardápio
- **THEN** a situação e o aviso mudam sem recarregar a página, e o leitor de tela anuncia o aviso

#### Scenario: Produto esgota com a página aberta
- **WHEN** um produto esgota
- **THEN** ele ganha a marca e perde o botão

#### Scenario: Volta à página
- **WHEN** o cliente volta da conversa do WhatsApp para a página
- **THEN** ela se atualiza sem esperar os 60 segundos

#### Scenario: Página fora da tela
- **WHEN** a página não está visível
- **THEN** ela não faz pedidos à rede

#### Scenario: Sem internet ou com falha
- **WHEN** a atualização falha
- **THEN** a página continua como estava e tenta de novo na próxima vez

#### Scenario: Nada mudou
- **WHEN** a atualização não traz mudança
- **THEN** a página não é baixada de novo
