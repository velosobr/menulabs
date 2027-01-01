# dashboard-app-session Specification

## Purpose

Mantém o lojista conectado no app durante o serviço, inclusive em rede ruim, sem deixar no aparelho nada que outra pessoa possa copiar e usar.

## Requirements

### Requirement: Sessão na área protegida do sistema
O app SHALL guardar o refresh token só na área protegida do sistema: Android Keystore, Keychain do macOS, DPAPI do Windows ou Secret Service do Linux. Ele MUST NOT aparecer em arquivo sem criptografia, preferência, backup, log ou linha de comando. O token de acesso e a senha MUST NOT ser gravados.

#### Scenario: Busca no aparelho
- **WHEN** alguém lê os arquivos do app depois do login
- **THEN** não encontra token nem senha

#### Scenario: Sistema sem área protegida
- **WHEN** o computador não oferece a área protegida, ou ela recusa a gravação
- **THEN** a sessão vale até o app fechar, e nada é gravado

#### Scenario: Arquivo copiado para outro aparelho
- **WHEN** o arquivo cifrado do app chega a outro aparelho
- **THEN** ele não abre a sessão

#### Scenario: Outro servidor
- **WHEN** o app passa a usar outro endereço da API
- **THEN** a sessão do endereço anterior não é enviada a ele

### Requirement: Renovação uma por vez
Ao receber 401, o app SHALL renovar a sessão e repetir a requisição uma vez. Requisições simultâneas SHALL esperar a mesma renovação, e uma resposta atrasada MUST NOT provocar outra.

#### Scenario: Token vencido com a fila e o canal abertos
- **WHEN** várias requisições recebem 401 ao mesmo tempo
- **THEN** o servidor recebe uma renovação, e todas seguem com o token novo

#### Scenario: Recusa atrasada
- **WHEN** um 401 do token antigo chega depois da renovação
- **THEN** a requisição é repetida com o token novo, sem renovar de novo

#### Scenario: App aberto duas vezes no computador
- **WHEN** a pessoa abre o app com ele já aberto
- **THEN** só o primeiro continua, e a sessão não é usada por dois

#### Scenario: Tela fechada durante a renovação
- **WHEN** a pessoa sai da tela que esperava a renovação
- **THEN** a renovação termina, e o token novo é guardado

### Requirement: Queda não encerra a sessão
A sessão SHALL terminar só quando a renovação recebe 401 do contrato ou a pessoa sai. Queda de rede, resposta perdida, 5xx, 429 e resposta ilegível MUST NOT encerrá-la.

#### Scenario: Resposta perdida
- **WHEN** a conexão cai antes de a resposta da renovação chegar
- **THEN** o app repete com o mesmo refresh token e continua conectado

#### Scenario: Servidor fora do ar
- **WHEN** a renovação recebe 5xx
- **THEN** a pessoa continua conectada, e a fila segue tentando no tempo pedido pelo servidor

#### Scenario: Página de login de uma rede Wi-Fi
- **WHEN** a rede responde no lugar do servidor, com qualquer página ou redirecionamento
- **THEN** a sessão continua, e o token não é enviado a outro endereço

#### Scenario: App encerrado no meio da troca
- **WHEN** o app para depois de renovar e antes de guardar o token novo
- **THEN** o token anterior ainda abre a sessão

### Requirement: Fim da sessão
Quando o servidor encerra a sessão, o app SHALL apagar o que guardou, fechar a fila e mostrar Entrar com o aviso de que ela terminou.

#### Scenario: Senha trocada em outro lugar
- **WHEN** o servidor encerra a sessão com a fila aberta
- **THEN** o app mostra Entrar com o aviso, sem pedidos na tela

#### Scenario: Sessão vencida com o app fechado
- **WHEN** a pessoa abre o app depois de 60 dias
- **THEN** o mesmo aviso aparece

### Requirement: Requisição só da própria sessão
Uma requisição SHALL usar só o token da sessão em que nasceu.

#### Scenario: Troca de conta com requisição pendente
- **WHEN** uma requisição da conta anterior recebe 401 depois de outra pessoa entrar
- **THEN** ela falha, sem usar o token da conta nova

#### Scenario: Saída durante a renovação
- **WHEN** a pessoa sai com uma renovação em andamento
- **THEN** o token que chegar não é guardado, e a sessão é encerrada no servidor

### Requirement: Encerramento no servidor
Ao sair, o app SHALL pedir ao servidor o fim da sessão. A falha desse pedido MUST NOT devolver a sessão ao aparelho.

#### Scenario: Saída com conexão
- **WHEN** a pessoa sai
- **THEN** o servidor deixa de aceitar os tokens daquela sessão
