# Spec Delta

## Purpose

Define como o cliente monta um produto no site da loja, com o mesmo resultado quando a loja deixa a animação ligada e quando a desliga.

## ADDED Requirements

### Requirement: Preço a cada escolha
A página do produto SHALL mostrar o preço da escolha atual e atualizá-lo a cada mudança, segundo as regras de `product-pricing`.

#### Scenario: Página aberta
- **WHEN** o cliente abre a página do produto
- **THEN** um tamanho já está escolhido, e o preço dele aparece no HTML recebido

#### Scenario: Mais acompanhamentos que os inclusos
- **GIVEN** um grupo com 3 unidades inclusas
- **WHEN** o cliente escolhe quatro acompanhamentos
- **THEN** só o mais barato é cobrado

#### Scenario: Limite do grupo
- **WHEN** o cliente atinge o máximo do grupo
- **THEN** as outras opções ficam desligadas até ele retirar uma

#### Scenario: Produto que não existe
- **WHEN** a loja ou o produto não existe
- **THEN** a resposta é 404

### Requirement: Mesma montagem com e sem animação
As opções, os textos, os limites e o preço SHALL ser os mesmos com a animação ligada e desligada.

#### Scenario: Mesma escolha nos dois modos
- **WHEN** a mesma escolha é feita em uma loja com a animação e em outra sem ela
- **THEN** as duas páginas mostram as mesmas opções e o mesmo preço a cada passo

#### Scenario: Animação que não carrega
- **WHEN** o código da animação falha ou não chega
- **THEN** o cliente continua escolhendo, e o preço continua certo

### Requirement: Loja sem animação não baixa a animação
A página de uma loja que desligou a animação MUST NOT conter o desenho nem pedir o código da animação.

#### Scenario: Animação desligada
- **WHEN** o cliente abre um produto com desenho em uma loja que desligou a animação
- **THEN** o HTML não tem o desenho, e nenhum arquivo da animação é pedido

#### Scenario: Animação ligada
- **WHEN** o cliente abre o mesmo produto em uma loja com a animação ligada
- **THEN** o desenho já vem no HTML, e o código da animação não atrasa a página

### Requirement: Desenho igual à escolha
Com a animação ligada, o desenho SHALL mostrar exatamente os acompanhamentos escolhidos. Cada um cai no lugar em menos de meio segundo.

#### Scenario: Acompanhamento escolhido
- **WHEN** o cliente escolhe um acompanhamento
- **THEN** ele cai no copo em menos de meio segundo e fica lá

#### Scenario: Acompanhamento retirado
- **WHEN** o cliente retira um acompanhamento, mesmo durante a queda dele
- **THEN** ele sai do copo

#### Scenario: Página com escolha restaurada
- **WHEN** o navegador reabre a página com opções já marcadas
- **THEN** o desenho e o preço correspondem a elas

### Requirement: Toque durante o movimento
A página MUST aceitar a próxima escolha enquanto outra ainda está em movimento, sem esperar, perder nem reiniciar nenhuma.

#### Scenario: Toques seguidos
- **WHEN** o cliente toca em outra opção antes de a anterior terminar de cair
- **THEN** as duas ficam escolhidas, o preço conta as duas, e a primeira segue do ponto em que estava

### Requirement: Preferência por menos movimento
Quando o aparelho pede redução de movimento, o desenho SHALL mudar sem nenhum movimento, inclusive se a preferência mudar com a página aberta.

#### Scenario: Movimento reduzido
- **WHEN** o cliente com redução de movimento escolhe um acompanhamento
- **THEN** ele aparece direto no lugar

### Requirement: Desenho não substitui texto
O desenho SHALL ser ignorado por leitores de tela, e o que ele mostra MUST estar também nas opções marcadas. A mudança de preço SHALL ser anunciada.

#### Scenario: Leitor de tela
- **WHEN** o cliente usa leitor de tela e marca uma opção
- **THEN** ele ouve a opção marcada e o novo preço, sem descrição repetida do desenho

### Requirement: Montagem sem JavaScript
Sem JavaScript, a página SHALL mostrar opções e preços, avisar que a montagem precisa dele e MUST NOT mostrar um total que não acompanha a escolha.

#### Scenario: Script bloqueado
- **WHEN** o cliente abre a página sem JavaScript
- **THEN** ele lê as opções com os preços e o aviso, e nenhum total aparece
