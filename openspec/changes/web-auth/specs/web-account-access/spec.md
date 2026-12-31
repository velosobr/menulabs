# Spec Delta

## Purpose

Permite que o lojista entre, crie a conta e recupere o acesso pelo celular ou computador, sem ajuda e sem que as telas revelem quem tem conta.

## ADDED Requirements

### Requirement: Entrar com e-mail e senha
O painel SHALL permitir entrar com e-mail e senha e explicar cada recusa.

#### Scenario: Dados recusados
- **WHEN** o servidor recusa o e-mail ou a senha
- **THEN** o aviso diz que um dos dois não confere, sem dizer qual, e o que foi digitado continua nos campos

#### Scenario: Muitas tentativas
- **WHEN** o servidor pede para esperar
- **THEN** o aviso diz quantos minutos faltam, ou só para esperar um pouco quando o servidor não informa o tempo

### Requirement: Telas que não revelam contas
As telas de entrar e de recuperar a senha MUST NOT mostrar diferença entre um e-mail com conta e um sem conta, mesmo se o servidor responder diferente.

#### Scenario: Recuperação de e-mail sem conta
- **WHEN** a pessoa pede o link para um e-mail sem conta
- **THEN** a tela é igual à de um e-mail com conta

#### Scenario: Servidor responde que não encontrou
- **WHEN** o servidor responde 404 na entrada ou na recuperação
- **THEN** a mensagem é a de falha comum, sem dizer que algo não foi encontrado

### Requirement: Sair
A pessoa SHALL poder sair, e o painel só SHALL dizer que saiu depois da confirmação do servidor.

#### Scenario: Saída
- **WHEN** a pessoa toca em Sair
- **THEN** aparece Entrar, sem aviso, e o botão Voltar do navegador não mostra a conta

#### Scenario: Sem internet ao sair
- **WHEN** o servidor não responde
- **THEN** o painel diz que não conseguiu sair e continua com a sessão

### Requirement: Criar conta
O painel SHALL criar a conta com nome, e-mail e senha e já deixar a pessoa conectada.

#### Scenario: Conta criada
- **WHEN** o cadastro é aceito
- **THEN** a página inicial diz que a conta está pronta e que falta criar a loja

#### Scenario: Campos com erro
- **WHEN** a pessoa envia nome vazio, e-mail inválido ou senha curta
- **THEN** cada campo mostra o erro, o foco vai para o primeiro e nada é enviado

#### Scenario: E-mail indisponível
- **WHEN** o servidor recusa o e-mail
- **THEN** o aviso sugere entrar ou recuperar a senha

### Requirement: Senha simples
A senha SHALL pedir só de 8 a 128 caracteres, em um campo que pode ser mostrado, colado e preenchido pelo gerenciador de senhas. O painel MUST dizer essa regra antes do envio.

#### Scenario: Senha muito usada
- **WHEN** o servidor recusa a senha por ser comum
- **THEN** o campo explica o motivo e sugere juntar algumas palavras

### Requirement: Recuperar a senha
O painel SHALL enviar o pedido de recuperação e permitir criar a senha nova pelo link do e-mail.

#### Scenario: Senha trocada
- **WHEN** a pessoa abre o link e salva a senha nova
- **THEN** aparece Entrar, com o aviso de que a senha foi trocada

#### Scenario: Link vencido, usado ou incompleto
- **WHEN** o link não vale mais ou veio sem o código
- **THEN** a tela explica e oferece pedir outro

#### Scenario: Código do link
- **WHEN** a pessoa abre o link do e-mail
- **THEN** o código sai do endereço da página e não vai para o servidor antes do envio da senha

### Requirement: Um envio por vez
Um formulário de acesso MUST NOT ser enviado de novo enquanto o envio anterior não termina.

#### Scenario: Toque duplo
- **WHEN** a pessoa toca duas vezes seguidas no botão ou aperta Enter várias vezes
- **THEN** há uma requisição só

### Requirement: Aparência do design aprovado
As telas SHALL seguir as situações da página "Entrar e conta" do design, em claro e escuro, no celular e no computador.

#### Scenario: Celular com letra ampliada
- **WHEN** uma das telas abre em 390 px com a letra em 200%, ou em 320 px
- **THEN** nenhum texto é cortado, e a página não passa da largura da tela
