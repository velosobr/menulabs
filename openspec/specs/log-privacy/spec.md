# log-privacy Specification

## Purpose

Impede que dados pessoais cheguem a logs, métricas e rastreamento, com verificação automática em vez de orientação.

## Requirements

### Requirement: Máscara na saída do log
O backend SHALL mascarar e-mail, CPF e telefone em todo registro de log, inclusive em exceções, em todos os ambientes.

#### Scenario: Dado na mensagem de uma exceção
- **WHEN** uma exceção registrada contém um e-mail
- **THEN** o log mostra o e-mail mascarado

#### Scenario: Identificadores preservados
- **WHEN** o registro contém um UUID ou um identificador de rastreamento
- **THEN** eles aparecem sem alteração

### Requirement: Requisição não registrada
Corpo, cabeçalhos, parâmetros de consulta e caminho real da requisição MUST NOT aparecer em logs, métricas ou rastreamento.

#### Scenario: Caminho com valor secreto
- **WHEN** a requisição usa um caminho com um código secreto
- **THEN** métricas e rastreamento mostram só o modelo do caminho

### Requirement: Erro do banco sem valores
Um erro do banco SHALL ser registrado sem os valores gravados.

#### Scenario: Valor repetido
- **WHEN** uma gravação viola uma regra de unicidade com um nome de pessoa
- **THEN** o log mostra a regra violada e não mostra o nome

#### Scenario: Migração que falha
- **WHEN** uma migração falha por causa de uma linha com um nome de pessoa
- **THEN** o erro não mostra o nome

#### Scenario: Gravação recusada pelo isolamento
- **WHEN** o banco recusa uma linha de outra loja com um nome de pessoa
- **THEN** o log mostra a recusa e não mostra o nome

### Requirement: Verificação automática de vazamento
Um teste SHALL enviar valores pessoais falsos por todas as entradas de uma requisição e falhar se algum aparecer em logs, métricas ou rastreamento.

#### Scenario: Registro de requisições ligado por engano
- **WHEN** alguém liga o registro do conteúdo das requisições
- **THEN** o build falha

#### Scenario: Pedido e canal de tempo real
- **WHEN** um pedido com nome e telefone é criado, listado e entregue pelo canal
- **THEN** nenhum dos dois aparece em logs, métricas ou rastreamento

### Requirement: Toda saída passa pelo log
O build SHALL falhar quando o código de produção escrever direto na saída padrão.

#### Scenario: Escrita direta
- **WHEN** alguém usa `println` no código de produção
- **THEN** o build falha

### Requirement: Rastreamento entre aplicações
O backend SHALL continuar o rastreamento recebido no cabeçalho `traceparent` e incluir seu identificador nos logs, sem exigir um coletor.

#### Scenario: Chamada com rastreamento
- **WHEN** a requisição traz um `traceparent`
- **THEN** os logs dela mostram o mesmo identificador

#### Scenario: Sem coletor
- **WHEN** nenhum coletor está configurado
- **THEN** o backend funciona sem registrar erros de envio

### Requirement: Erro no rastreamento sem texto
O rastreamento SHALL registrar que houve erro e MUST NOT guardar a mensagem nem a pilha da exceção.

#### Scenario: Exceção em um filtro
- **WHEN** um filtro lança uma exceção com um e-mail na mensagem
- **THEN** o rastreamento mostra o erro sem o e-mail

### Requirement: Mesma proteção no BFF
O BFF SHALL seguir os requisitos de máscara, requisição não registrada, verificação de vazamento e saída pelo log que valem para o backend.

#### Scenario: Erro do backend que repete a requisição
- **WHEN** o backend responde um erro com dados pessoais no corpo
- **THEN** nada disso aparece em logs, métricas ou rastreamento do BFF

#### Scenario: Pedido e canal de tempo real
- **WHEN** um pedido com nome e telefone é criado, listado e entregue pelo canal, ou chega ilegível do backend
- **THEN** nenhum dos dois aparece em logs, métricas ou rastreamento do BFF

#### Scenario: Página do site
- **WHEN** uma página do site é aberta com dados pessoais no endereço, ou falha por causa de um erro do backend que os repete
- **THEN** nada disso aparece em logs, métricas ou rastreamento do BFF

### Requirement: Credenciais fora dos registros
Senha, token de acesso, refresh token e chave de assinatura MUST NOT aparecer em logs, métricas ou rastreamento do backend nem do BFF, inclusive quando a requisição é recusada. Backend e BFF SHALL mascarar os tokens que chegarem ao log.

#### Scenario: Uso completo da conta
- **WHEN** alguém se cadastra, entra, erra a senha, renova, reutiliza um token, confirma a senha e sai
- **THEN** nome, e-mail, senha e tokens não aparecem em logs, métricas ou rastreamento

#### Scenario: Uso completo pelo BFF
- **WHEN** o mesmo acontece pelo BFF, nos dois formatos, inclusive com o backend falhando e com o limite atingido
- **THEN** nome, e-mail, senha, tokens e cookie não aparecem em logs, métricas ou rastreamento do BFF

#### Scenario: Senha registrada por engano
- **WHEN** alguém registra o corpo de um cadastro no log
- **THEN** o build falha

#### Scenario: Token em uma mensagem de erro
- **WHEN** uma exceção registrada contém um token
- **THEN** o log mostra o token mascarado

### Requirement: Dados do pedido fora do log do app
Nome, telefone e endereço do cliente MUST NOT ser escritos no log do app, inclusive quando a leitura de um pedido falha. O app MUST NOT guardar pedidos no aparelho.

#### Scenario: Pedido ilegível
- **WHEN** o app recebe um pedido que não consegue ler
- **THEN** nada do conteúdo dele aparece na saída do app

### Requirement: Recuperação fora dos registros
O token de recuperação, o link e o e-mail do destinatário MUST NOT aparecer em logs, métricas ou rastreamento do backend nem do BFF, inclusive quando o envio falha.

#### Scenario: Recuperação completa
- **WHEN** alguém pede o link, erra a senha nova, troca a senha e repete o link
- **THEN** e-mail, senha e token não aparecem em logs, métricas ou rastreamento

#### Scenario: Recuperação pelo BFF
- **WHEN** o pedido e a troca passam pelo BFF, inclusive com o backend falhando com um erro que repete o token
- **THEN** e-mail, senha e token não aparecem em logs, métricas ou rastreamento do BFF

#### Scenario: Falha que repete a mensagem
- **WHEN** o servidor de e-mail falha com um erro que contém o endereço e o link
- **THEN** o log mostra a falha com os dois mascarados

### Requirement: Operações administrativas fora dos registros
E-mail, nome, senha, token e link MUST NOT aparecer em logs, métricas ou rastreamento quando um administrador ajuda uma pessoa ou bloqueia uma loja, inclusive quando a operação é recusada. O log SHALL mostrar o identificador da operação.

#### Scenario: Ajuda completa
- **WHEN** o administrador envia um link, pede a troca de e-mail, erra o endereço e bloqueia a loja da pessoa
- **THEN** o log mostra as operações, e nenhum dado pessoal aparece em logs, métricas ou rastreamento
