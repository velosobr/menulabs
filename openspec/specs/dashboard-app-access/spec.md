# dashboard-app-access Specification

## Purpose

Leva o lojista até a fila da loja dele no Android e no computador, e o deixa sair sem que os pedidos fiquem à vista.

## Requirements

### Requirement: Entrar
O app SHALL entrar com e-mail e senha, e SHALL mostrar as situações do design aprovado: campos com erro, recusa, muitas tentativas, envio em andamento e sessão encerrada.

#### Scenario: Dados certos
- **WHEN** a pessoa envia e-mail e senha corretos
- **THEN** o app abre a loja dela

#### Scenario: Dados errados
- **WHEN** o servidor recusa
- **THEN** o app diz que e-mail ou senha não conferem, sem dizer qual, e o e-mail continua no campo

#### Scenario: Campo vazio ou e-mail incompleto
- **WHEN** a pessoa toca em Entrar com um campo inválido
- **THEN** o erro aparece no campo, o foco vai para ele, e nada é enviado

#### Scenario: Muitas tentativas
- **WHEN** a resposta é 429 com `Retry-After`
- **THEN** o app diz quantos minutos esperar

#### Scenario: Toque duplo
- **WHEN** a pessoa toca duas vezes em Entrar
- **THEN** o servidor recebe um envio

#### Scenario: Sem conexão
- **WHEN** o servidor não responde
- **THEN** o app explica a falha, e os campos continuam preenchidos

### Requirement: Conta e senha pela web
O app SHALL dizer que a conta é criada e a senha é recuperada pelo navegador, com o endereço do painel, e SHALL abrir a página certa ao toque. O e-mail digitado MUST NOT ir no endereço.

#### Scenario: Sem conta
- **WHEN** a pessoa toca na frase de criar conta
- **THEN** o navegador abre a página de criar conta do painel

#### Scenario: Senha esquecida
- **WHEN** a pessoa toca na frase de recuperar a senha
- **THEN** o navegador abre a página de recuperar a senha do painel

#### Scenario: Aparelho sem navegador
- **WHEN** nenhum navegador abre
- **THEN** o app continua, com o endereço escrito na tela

### Requirement: Loja que abre
Com uma loja, o app SHALL abrir direto a fila dela. Com várias, SHALL pedir a escolha e, nas próximas aberturas, abrir a última escolhida. Sem loja, SHALL explicar que ela é criada pela web.

#### Scenario: Uma loja
- **WHEN** a conta tem uma loja
- **THEN** a fila dela abre sem outro toque

#### Scenario: Várias lojas
- **WHEN** a conta tem mais de uma loja, e nenhuma foi escolhida neste aparelho
- **THEN** o app mostra a lista

#### Scenario: Aberto de novo
- **WHEN** a pessoa fecha e abre o app, mesmo sem conexão
- **THEN** ele volta para a última loja, sem pedir a senha

#### Scenario: Troca de loja
- **WHEN** a pessoa escolhe outra loja em "Suas lojas"
- **THEN** a fila da anterior fecha, e a da escolhida abre

#### Scenario: Nenhuma loja
- **WHEN** a conta não tem loja
- **THEN** o app diz isso e leva ao endereço do painel

### Requirement: Sair
O app SHALL oferecer Sair em "Suas lojas", com qualquer número de lojas. Sair SHALL valer na hora no aparelho, também sem conexão.

#### Scenario: Saída com a fila aberta
- **WHEN** a pessoa sai
- **THEN** o canal ao vivo fecha, nenhum pedido continua na tela ou na memória, e Entrar aparece sem aviso

#### Scenario: Saída sem conexão
- **WHEN** a pessoa sai sem internet e abre o app de novo
- **THEN** o app pede a senha

#### Scenario: Outra conta
- **WHEN** outra pessoa entra depois
- **THEN** ela não vê pedido, loja ou e-mail da anterior
