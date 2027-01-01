# store-profile Specification

## Purpose

Permite que uma conta crie a própria loja, com nome, marca e um link público só dela, e que qualquer cliente chegue à loja por esse link.

## Requirements

### Requirement: Criação da loja
O backend SHALL criar uma loja com nome e link para quem tem sessão, e quem cria SHALL ser dono dela. A loja e o vínculo MUST ser gravados juntos ou não ser gravados.

#### Scenario: Primeira loja
- **WHEN** uma conta sem loja envia nome e link válidos
- **THEN** a resposta é 201, com o perfil e o endereço público, e a loja aparece na conta

#### Scenario: Sem sessão
- **WHEN** a criação chega sem sessão
- **THEN** a resposta é 401, e nada é gravado

#### Scenario: Campo inválido
- **WHEN** o nome está vazio ou o link foge do formato
- **THEN** a resposta é 400, com `VALIDATION_FAILED` e o campo

### Requirement: Limite de lojas por conta
Uma conta SHALL poder ser dona de até 5 lojas, mesmo com criações simultâneas.

#### Scenario: Sexta loja
- **WHEN** a dona de 5 lojas tenta criar outra
- **THEN** a resposta é 422, com `STORE_LIMIT_REACHED`, e o link continua livre

### Requirement: Link único
Um link SHALL pertencer a uma só loja em toda a plataforma, e um link em uso ou reservado SHALL ser recusado da mesma forma.

#### Scenario: Link repetido
- **WHEN** alguém cria uma loja com o link de outra
- **THEN** a resposta é 409, com `SLUG_UNAVAILABLE`, e nada é gravado

#### Scenario: Cadastros simultâneos
- **WHEN** várias contas pedem o mesmo link ao mesmo tempo
- **THEN** uma recebe a loja, e as outras recebem 409

#### Scenario: Link reservado
- **WHEN** alguém pede um link usado pelo próprio site, como `images`, `api` ou `assets`, ou que começa com `menulabs`
- **THEN** a resposta é 409, com `SLUG_UNAVAILABLE`

### Requirement: Troca do link
A loja SHALL poder trocar de link, e os links antigos SHALL continuar dela e levar ao atual. Uma loja SHALL ter até 5 links, contando os antigos.

#### Scenario: Link antigo
- **WHEN** um cliente procura a loja por um link antigo
- **THEN** encontra a mesma loja, com o link atual

#### Scenario: Link antigo pedido por outra loja
- **WHEN** outra loja pede um link que esta já usou
- **THEN** a resposta é 409, com `SLUG_UNAVAILABLE`

#### Scenario: Volta a um link antigo
- **WHEN** a loja volta a um link que já foi dela
- **THEN** ele passa a ser o atual, sem contar de novo no limite

#### Scenario: Sexto link
- **WHEN** a loja com 5 links pede um novo
- **THEN** a resposta é 422, com `SLUG_LIMIT_REACHED`, e nada muda

### Requirement: Edição do perfil
A dona SHALL poder trocar nome, link, cor, logo, capa e WhatsApp em uma só operação. Uma recusa MUST NOT mudar nenhum campo.

#### Scenario: Marca alterada
- **WHEN** a dona envia nome, cor, logo e capa novos
- **THEN** a resposta traz o perfil novo, com os endereços das imagens

#### Scenario: Marca removida
- **WHEN** a dona envia cor, logo, capa e WhatsApp sem valor
- **THEN** a loja volta à cor padrão e fica sem os outros três

#### Scenario: Cor inválida
- **WHEN** a cor não está no formato `#RRGGBB`
- **THEN** a resposta é 422, com `BRAND_COLOR_INVALID`, e nada muda

### Requirement: Imagens da própria loja
Logo e capa SHALL ser imagens enviadas para a mesma loja, e o uso delas SHALL ser declarado junto com a gravação do perfil.

#### Scenario: Imagem de outra loja
- **WHEN** a dona usa como logo a imagem de outra loja
- **THEN** a resposta é 400, com o campo, igual à de uma imagem que não existe, e nada muda

#### Scenario: Logo trocado
- **WHEN** a dona troca o logo
- **THEN** o novo fica protegido da remoção, e o antigo é removido depois de 24 horas

### Requirement: Edição sobre versão antiga recusada
O perfil SHALL ter uma versão que cresce a cada mudança, e uma edição SHALL informar a versão que a tela mostrava.

#### Scenario: Duas telas
- **WHEN** duas telas abertas na mesma versão salvam mudanças
- **THEN** a primeira é aceita, e a segunda recebe 409, com `EDIT_CONFLICT`, sem mudar nada

#### Scenario: Edições simultâneas
- **WHEN** várias edições da mesma versão chegam ao mesmo tempo
- **THEN** só uma é aceita

### Requirement: Consulta pública pelo link
Qualquer pessoa SHALL encontrar uma loja que não está bloqueada pelo link atual ou por um antigo, e a resposta MUST trazer só o que o site mostra a todos: identificador, perfil, abertura, horários, entrega e retirada. O endereço SHALL aparecer somente com a retirada ligada.

#### Scenario: Link que não existe
- **WHEN** alguém procura um link que nenhuma loja tem
- **THEN** a resposta é 404

#### Scenario: Loja bloqueada
- **WHEN** alguém procura uma loja bloqueada
- **THEN** a resposta é igual à de um link que não existe

#### Scenario: Conteúdo da resposta
- **WHEN** alguém encontra a loja pelo link
- **THEN** a resposta não traz versões, dono nem links antigos

#### Scenario: Loja que só entrega
- **GIVEN** uma loja com endereço salvo e retirada desligada
- **WHEN** alguém a encontra pelo link
- **THEN** a resposta não traz o endereço
