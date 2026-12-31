# web-session Specification

## Purpose

Mantém o lojista conectado no painel web, com várias abas e rede ruim, sem deixar no navegador nada que sirva para entrar na conta dele.

## Requirements

### Requirement: Token fora do alcance do navegador
O painel MUST NOT gravar token ou senha em armazenamento, endereço, histórico ou console, e MUST pedir que o refresh token venha no cookie.

#### Scenario: Depois de usar os três fluxos
- **WHEN** a pessoa cria a conta, sai, entra e troca a senha
- **THEN** nenhum token ou senha aparece no armazenamento, nos cookies visíveis ao JavaScript, no endereço ou no console

#### Scenario: Refresh token no corpo
- **WHEN** a resposta traz um refresh token no corpo por engano
- **THEN** o painel o ignora

### Requirement: Sessão retomada ao abrir
O painel SHALL retomar a sessão ao abrir ou recarregar uma página, sem pedir a senha, enquanto ela valer.

#### Scenario: Página recarregada
- **WHEN** a pessoa com sessão recarrega a página
- **THEN** a mesma página abre, sem passar por Entrar

#### Scenario: Servidor fora do ar ao abrir
- **WHEN** a sessão não pode ser conferida por falta de resposta
- **THEN** o painel explica a falha e oferece tentar de novo, sem encerrar a sessão

### Requirement: Uma renovação por vez
O painel SHALL renovar o acesso uma vez quando uma requisição recebe 401, repetir a requisição e nunca ter duas renovações em andamento no mesmo navegador.

#### Scenario: Várias requisições
- **WHEN** cinco requisições recebem 401 juntas
- **THEN** há uma renovação, e as cinco são repetidas com o acesso novo

#### Scenario: Várias abas
- **WHEN** o acesso vence em várias abas ao mesmo tempo
- **THEN** as renovações acontecem em fila, e nenhuma aba perde a sessão

#### Scenario: Conexão cai na renovação
- **WHEN** a renovação não recebe resposta
- **THEN** a página explica a falha, e a sessão continua para a próxima tentativa

### Requirement: Fim da sessão com a página aberta
Quando a sessão termina, o painel SHALL levar a pessoa para Entrar, dizer por que e apagar da memória os dados da conta.

#### Scenario: Sessão encerrada pelo servidor
- **WHEN** a renovação recebe 401 com uma página aberta
- **THEN** aparece Entrar, com o aviso de que a sessão terminou

#### Scenario: Saída em outra aba
- **WHEN** a pessoa sai em uma aba
- **THEN** as outras abas também vão para Entrar, sem mostrar dados da conta

#### Scenario: Outra conta em outra aba
- **WHEN** outra conta entra em uma aba
- **THEN** as outras abas passam a mostrar os dados da conta nova

### Requirement: Página protegida
Uma página do painel MUST NOT mostrar nada da conta nem pedir dados dela sem sessão. Depois de entrar, a pessoa SHALL voltar para a página que pediu.

#### Scenario: Link direto sem sessão
- **WHEN** alguém sem sessão abre uma página do painel
- **THEN** aparece Entrar e, depois de entrar, a página pedida

#### Scenario: Volta para fora do painel
- **WHEN** um link para Entrar traz um endereço de outro site como destino
- **THEN** o painel o ignora e abre a página inicial

#### Scenario: Entrar com sessão aberta
- **WHEN** a pessoa com sessão abre Entrar ou Criar conta
- **THEN** a página inicial abre no lugar
