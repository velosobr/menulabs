# Spec Delta

## Purpose

Permite que a loja diga como recebe e para qual conta vai o Pix, com proteção contra a troca da chave por outra pessoa.

## ADDED Requirements

### Requirement: Meios aceitos pela loja
Quem tem vínculo com a loja SHALL escolher pelo menos um meio entre Pix, dinheiro e cartão. Uma loja nova SHALL começar sem nenhum e, até escolher, MUST NOT aceitar pedido. Uma recusa MUST NOT mudar nada.

#### Scenario: Dinheiro e cartão
- **WHEN** a dona envia dinheiro e cartão
- **THEN** a resposta traz os dois, e a loja passa a aceitá-los nos pedidos

#### Scenario: Nenhum meio
- **WHEN** a dona envia a lista vazia
- **THEN** a resposta é 400, com o campo dos meios

#### Scenario: Pix sem conta
- **WHEN** a dona aceita Pix sem informar a conta
- **THEN** a resposta é 400, com o campo da conta

#### Scenario: Pix desligado com a conta guardada
- **WHEN** a dona deixa de aceitar Pix e mantém a conta
- **THEN** pedidos novos com Pix são recusados, e a conta continua guardada

#### Scenario: Meios na consulta pública da loja
- **WHEN** alguém abre a loja pelo link
- **THEN** a resposta traz os meios aceitos, sem a chave, o recebedor nem a cidade

### Requirement: Chave Pix válida
A chave SHALL ser um CPF, um CNPJ, um celular com `+` e código do país, um e-mail ou uma chave aleatória, e SHALL ser guardada no formato do cadastro oficial. CPF e CNPJ SHALL ter dígitos verificadores corretos. O sistema MUST NOT adivinhar o tipo de um valor ambíguo.

#### Scenario: Chave com pontuação
- **WHEN** a dona envia um CPF com pontos e traço, um CNPJ com barra, um e-mail com maiúsculas ou um celular com espaços
- **THEN** a resposta traz a chave sem pontuação, e o e-mail em minúsculas

#### Scenario: CNPJ com letras
- **WHEN** a chave é um CNPJ alfanumérico com dígitos corretos
- **THEN** ela é aceita

#### Scenario: Dígito errado
- **WHEN** a chave é um CPF ou CNPJ com dígito verificador errado
- **THEN** a resposta é 400, com o campo da chave

#### Scenario: Celular sem código do país
- **WHEN** a dona envia onze dígitos que não formam um CPF
- **THEN** a resposta é 400, e nada é adivinhado

### Requirement: Recebedor que cabe no código
O nome SHALL ter até 25 caracteres, e a cidade, até 15, contados sem acentos. Os dois SHALL poder ser escritos no código Pix. Um valor maior MUST ser recusado, e nunca cortado.

#### Scenario: Nome com acento
- **WHEN** a dona envia "Açaí da Praça" e "São Paulo"
- **THEN** a resposta traz os dois como foram digitados

#### Scenario: Cidade comprida
- **WHEN** a cidade tem mais de 15 caracteres
- **THEN** a resposta é 400, com o campo da cidade

#### Scenario: Caractere sem equivalente
- **WHEN** o nome tem um emoji
- **THEN** a resposta é 400, com o campo do nome

### Requirement: Senha de novo para mudar a conta Pix
Informar, trocar ou remover a conta Pix, inclusive só o nome ou a cidade, SHALL exigir a senha digitada há no máximo 5 minutos. Mudar só os meios aceitos MUST NOT exigir.

#### Scenario: Troca sem a senha
- **WHEN** a dona troca a chave com a senha digitada há mais de 5 minutos
- **THEN** a resposta é 403, com `REAUTHENTICATION_REQUIRED`, e nada muda

#### Scenario: Remoção sem a senha
- **WHEN** a dona remove a conta Pix sem confirmar a senha
- **THEN** a resposta é 403, e a conta continua

#### Scenario: Só os meios
- **WHEN** a dona liga o cartão e envia a mesma conta Pix, mesmo com outra pontuação
- **THEN** a mudança é aceita sem a senha e sem registro

### Requirement: Registro da mudança da conta Pix
Cada mudança da conta Pix SHALL registrar quem, quando e as chaves anterior e nova, com o tipo e só uma parte do valor. A mudança e o registro SHALL ser gravados juntos, e a aplicação MUST NOT alterar nem apagar registros.

#### Scenario: Chave trocada
- **WHEN** a dona troca um CPF por uma chave aleatória
- **THEN** quem é da loja lê o registro, com o nome de quem trocou, sem nenhuma das chaves inteira

#### Scenario: Mudança recusada ou desfeita
- **WHEN** a troca é recusada ou falha no fim
- **THEN** não há registro, e a chave continua a mesma

#### Scenario: Só o recebedor
- **WHEN** a dona muda só o nome do recebedor
- **THEN** o registro diz que a chave é a mesma

### Requirement: Versão própria do pagamento
O pagamento SHALL ter a sua versão, que cresce a cada mudança aceita, e uma edição SHALL informar a versão que a tela mostrava. A versão dos outros ajustes MUST NOT mudar.

#### Scenario: Edição sobre versão antiga
- **WHEN** duas telas abertas na mesma versão salvam o pagamento
- **THEN** a primeira é aceita, e a segunda recebe 409, com `EDIT_CONFLICT`, sem mudar nada

#### Scenario: Edições simultâneas
- **WHEN** várias edições da mesma versão chegam ao mesmo tempo
- **THEN** só uma é aceita, com um só registro

### Requirement: Conta Pix só para quem é da loja
A conta Pix e o registro das mudanças SHALL ser lidos só por quem tem vínculo com a loja. O cliente SHALL ver a chave só dentro do código de um pedido a pagar.

#### Scenario: Outra conta
- **WHEN** quem não é da loja lê ou muda o pagamento dela
- **THEN** a resposta é 404, e nada muda

#### Scenario: Duas lojas
- **WHEN** a dona de duas lojas muda a chave de uma
- **THEN** a chave e o registro da outra não mudam
