# storefront-pages Specification

## ADDED Requirements

### Requirement: Carrinho com carga leve
O carrinho SHALL ficar utilizável em até 3 segundos, com itens e fotos, em um celular intermediário com 4G.

#### Scenario: Carrinho cheio de uma loja grande
- **WHEN** o CI abre o carrinho com itens com foto, na primeira visita e em 4G simulado, em uma loja com 50 produtos ou mais
- **THEN** ele fica utilizável em até 3 segundos, ou o CI falha

### Requirement: Carrinho sem JavaScript
Sem JavaScript, a página do carrinho SHALL dizer que precisa dele e levar ao cardápio, e MUST NOT dizer que o carrinho está vazio.

#### Scenario: Script bloqueado
- **WHEN** o cliente abre o carrinho sem JavaScript
- **THEN** ele vê o aviso e o caminho para o cardápio, sem total nem botão ativo

### Requirement: Dados digitados fora do armazenamento
O que o cliente digita MUST NOT ir para endereço, console ou armazenamento do navegador, exceto a observação do item, que SHALL ficar só na aba.

#### Scenario: Dados do cliente
- **WHEN** o cliente preenche nome e telefone
- **THEN** nenhum armazenamento do navegador os contém
