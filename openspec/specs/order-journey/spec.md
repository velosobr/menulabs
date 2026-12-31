# order-journey Specification

## Purpose

Define o que se garante de um pedido no caminho inteiro, do envio pelo cliente no site até a tela do lojista.

## Requirements

### Requirement: Pedido confirmado chega ao painel
Todo pedido confirmado ao cliente no site SHALL aparecer no app aberto da loja, com o mesmo número, o mesmo cliente, os mesmos itens e o mesmo total.

#### Scenario: Pedido enviado com o app aberto
- **WHEN** o cliente envia o pedido e a página confirma o número
- **THEN** o app da loja mostra esse número, com o cliente, os itens e o total

#### Scenario: Pedidos enviados sem conexão no app
- **WHEN** o app perde a conexão, clientes enviam pedidos e a conexão volta
- **THEN** todos os pedidos confirmados aparecem, sem ação da pessoa

### Requirement: Um pedido por envio
Cada envio do cliente SHALL aparecer no app uma única vez.

#### Scenario: Toque duplo
- **WHEN** o cliente toca duas vezes em "Enviar pedido"
- **THEN** o app mostra um pedido

#### Scenario: Volta de uma queda
- **WHEN** o app reconecta e recebe o que faltou
- **THEN** nenhum pedido aparece duas vezes

### Requirement: Pedido só na loja escolhida
Um pedido feito na página de uma loja MUST NOT aparecer no app de outra.

#### Scenario: Duas lojas abertas
- **WHEN** clientes enviam pedidos a duas lojas, com o app das duas aberto
- **THEN** cada app mostra só os pedidos da própria loja

### Requirement: Tempo até o painel
Com o app conectado, cada pedido SHALL aparecer na tela em até 5 segundos depois do toque em "Enviar pedido", e pelo menos metade deles em até 1 segundo.

#### Scenario: Pedido atrasado
- **WHEN** um pedido leva mais de 5 segundos
- **THEN** a verificação falha e informa o tempo

#### Scenario: Aviso interno que deixou de funcionar
- **WHEN** os pedidos passam a chegar só pela leitura periódica, ainda dentro dos 5 segundos
- **THEN** a verificação falha pelo tempo típico

### Requirement: App com a conta da loja
A verificação do caminho inteiro SHALL usar o app como o lojista usa: entrar com e-mail e senha na tela, escolher a loja e receber os pedidos, direto do BFF.

#### Scenario: Entrada no teste
- **WHEN** a verificação começa
- **THEN** o app entra com a conta de exemplo, e nenhum intermediário acrescenta a identidade

#### Scenario: Token recusado durante o serviço
- **WHEN** o servidor recusa o token de acesso com a fila aberta
- **THEN** o app renova a sessão, e os pedidos seguintes aparecem

#### Scenario: Depois de sair
- **WHEN** a pessoa sai
- **THEN** o BFF recusa os tokens daquela sessão
