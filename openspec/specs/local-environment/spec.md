# local-environment Specification

## Purpose

Permite que qualquer pessoa suba o que o projeto precisa na própria máquina com um comando documentado, sem configuração prévia.

## Requirements

### Requirement: Infraestrutura sobe com um comando
O projeto SHALL subir toda a infraestrutura local com um único comando documentado no README, sem exigir a criação prévia de arquivos de configuração.

#### Scenario: Primeiro uso após o clone
- **GIVEN** um clone novo e o Docker em execução
- **WHEN** a pessoa roda o comando documentado
- **THEN** o banco de dados sobe e aceita conexões com as credenciais locais documentadas

### Requirement: Comando só termina com o ambiente pronto
O comando SHALL terminar com sucesso somente quando todos os serviços iniciados estiverem prontos para uso, e SHALL terminar com erro se algum não ficar pronto.

#### Scenario: Ambiente saudável
- **WHEN** todos os serviços ficam prontos
- **THEN** o comando termina com código de sucesso

#### Scenario: Serviço que não fica pronto
- **WHEN** um serviço falha ao iniciar
- **THEN** o comando termina com código de erro

### Requirement: Serviços restritos à máquina local
Os serviços do ambiente local MUST aceitar conexões somente da própria máquina.

#### Scenario: Acesso por outra máquina da rede
- **WHEN** outra máquina da rede tenta conectar ao banco local
- **THEN** a conexão é recusada

### Requirement: Porta configurável
O projeto SHALL permitir trocar a porta local do banco sem editar arquivos versionados.

#### Scenario: Porta padrão ocupada
- **GIVEN** a porta padrão em uso por outro programa
- **WHEN** a pessoa informa outra porta pela variável documentada
- **THEN** o banco sobe na porta informada

### Requirement: Dados preservados entre execuções
O ambiente local SHALL preservar os dados do banco ao parar e subir de novo, e o README SHALL documentar como apagá-los.

#### Scenario: Reinício
- **GIVEN** dados gravados no banco local
- **WHEN** a pessoa para o ambiente e o sobe de novo
- **THEN** os dados continuam disponíveis

#### Scenario: Recomeço do zero
- **WHEN** a pessoa roda o comando documentado para apagar os dados
- **THEN** a próxima execução começa com o banco vazio

### Requirement: Credenciais exclusivas do ambiente local
As credenciais versionadas MUST servir somente ao ambiente local e estar identificadas assim no arquivo que as define.

#### Scenario: Leitura da configuração
- **WHEN** alguém lê o arquivo do ambiente local
- **THEN** encontra o aviso de que as credenciais valem só para uso local

### Requirement: Lojas de exemplo
O ambiente local SHALL subir com as lojas Brasa 27 e Massa da Praça e com uma conta documentada que é dona das duas. Fora dele, nenhuma das três MUST existir.

#### Scenario: Banco vazio
- **WHEN** a pessoa sobe o ambiente local pela primeira vez
- **THEN** a conta de exemplo entra e vê as duas lojas

#### Scenario: Banco já usado
- **WHEN** a pessoa sobe o ambiente de novo, depois de mudar uma loja de exemplo
- **THEN** a subida funciona, e a mudança continua

#### Scenario: Fora do ambiente local
- **WHEN** o backend sobe fora do ambiente local
- **THEN** a conta e as lojas de exemplo não são criadas

#### Scenario: Site e backend iguais
- **WHEN** o ambiente local está no ar
- **THEN** o link de cada loja de exemplo no site leva à mesma loja no backend

### Requirement: Cardápio das lojas de exemplo
No ambiente local, cada loja de exemplo SHALL ter um cardápio que pode ser pedido, igual ao que o site mostra.

#### Scenario: Site e backend iguais
- **WHEN** o ambiente local está no ar
- **THEN** todo produto do site existe no backend, com o mesmo nome, descrição, categoria e preço

#### Scenario: Banco de antes do cardápio
- **WHEN** a pessoa sobe o ambiente com um banco que tem as lojas e não tem cardápio
- **THEN** as lojas recebem o cardápio de exemplo

#### Scenario: Cardápio alterado
- **WHEN** a pessoa muda o cardápio de uma loja de exemplo e sobe o ambiente de novo
- **THEN** a mudança continua

### Requirement: Caixa de e-mail local
O ambiente local SHALL ter uma caixa que recebe todo e-mail do backend, aberta no navegador. Nenhum e-mail SHALL sair da máquina.

#### Scenario: Recuperação no ambiente local
- **WHEN** alguém pede o link com a conta de exemplo
- **THEN** o e-mail aparece na caixa local, com um link para o painel local

### Requirement: Lojas de exemplo abertas
No ambiente local, cada loja de exemplo SHALL aceitar pedidos de retirada a qualquer hora, no endereço que o site mostra.

#### Scenario: Pedido de madrugada
- **WHEN** alguém envia um pedido a uma loja de exemplo, em qualquer dia e hora
- **THEN** o pedido é aceito

#### Scenario: Banco de antes dos ajustes
- **WHEN** a pessoa sobe o ambiente com um banco que tem as lojas e não tem os ajustes
- **THEN** as lojas recebem os ajustes de exemplo

#### Scenario: Ajuste alterado
- **WHEN** a pessoa muda os horários ou a entrega de uma loja de exemplo e sobe o ambiente de novo
- **THEN** a mudança continua
