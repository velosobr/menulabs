# change-gate Specification

## Purpose

Define o que toda mudança precisa cumprir para entrar na `main`, sem gastar tempo verificando áreas que ela não afeta.

## Requirements

### Requirement: Mudanças entram por pull request
A `main` SHALL receber mudanças somente por pull request, inclusive de documentação e de administradores, sem exigir aprovação de outra pessoa.

#### Scenario: Push direto
- **WHEN** alguém, inclusive um administrador, envia um commit direto para a `main`
- **THEN** o envio é recusado

#### Scenario: Reescrita do histórico
- **WHEN** alguém tenta um force push na `main`
- **THEN** o envio é recusado

### Requirement: Verificação final obrigatória
O CI SHALL publicar um único resultado final obrigatório, com sucesso somente quando cada verificação tiver passado ou sido dispensada por não se aplicar à mudança.

#### Scenario: Verificação que falha
- **WHEN** uma verificação falha ou é cancelada
- **THEN** o resultado final falha e o merge fica bloqueado

#### Scenario: Verificação dispensada
- **WHEN** as verificações aplicáveis passam e as demais são dispensadas
- **THEN** o resultado final passa

### Requirement: CI proporcional à mudança
Em pull requests, o CI SHALL rodar o build e os testes somente das áreas alteradas e das que dependem delas.

#### Scenario: Só documentação
- **WHEN** o pull request altera só documentação ou artefatos do OpenSpec
- **THEN** nenhum build de aplicação roda
- **AND** as verificações de segurança rodam

#### Scenario: Código compartilhado
- **WHEN** o pull request altera uma área usada por outras
- **THEN** o CI verifica essa área e todas as que dependem dela

#### Scenario: Configuração comum do build
- **WHEN** o pull request altera a configuração comum do build Gradle
- **THEN** todas as áreas Gradle são verificadas

#### Scenario: Definição do CI
- **WHEN** o pull request altera a definição do CI
- **THEN** todas as verificações rodam

### Requirement: Verificação completa na main
O CI SHALL rodar todas as verificações a cada mudança que entra na `main`.

#### Scenario: Após o merge
- **WHEN** um pull request entra na `main`
- **THEN** todas as áreas são verificadas, inclusive as que ele não alterou

### Requirement: Dependência vulnerável é barrada
O CI SHALL falhar quando o pull request adicionar uma dependência com vulnerabilidade conhecida de gravidade alta ou crítica, e SHALL apenas avisar nas demais gravidades.

#### Scenario: Gravidade alta ou crítica
- **WHEN** o pull request adiciona uma dependência com vulnerabilidade alta ou crítica
- **THEN** o merge fica bloqueado

#### Scenario: Gravidade média ou baixa
- **WHEN** a vulnerabilidade da dependência adicionada é média ou baixa
- **THEN** ela aparece no resultado e o merge continua permitido

### Requirement: Vulnerabilidade em dependência existente gera aviso
O projeto SHALL avisar sobre vulnerabilidades descobertas em dependências já usadas, sem bloquear mudanças não relacionadas.

#### Scenario: Divulgação posterior
- **WHEN** uma vulnerabilidade é divulgada em uma dependência já presente na `main`
- **THEN** o mantenedor recebe um alerta
- **AND** pull requests não relacionados continuam podendo entrar

### Requirement: Falha de segurança no código é barrada
O projeto SHALL analisar o código das linguagens suportadas em todo pull request e bloquear o merge quando houver nova falha de segurança alta ou crítica.

#### Scenario: Falha alta ou crítica
- **WHEN** a análise encontra uma nova falha de segurança alta ou crítica no pull request
- **THEN** o merge fica bloqueado

#### Scenario: Falha média ou baixa
- **WHEN** a análise encontra só falhas médias ou baixas
- **THEN** elas aparecem no pull request e o merge continua permitido

### Requirement: Ambiente local verificado
O CI SHALL subir o ambiente local quando a sua definição mudar e falhar se ele não ficar pronto.

#### Scenario: Definição quebrada
- **WHEN** um pull request altera o ambiente local de forma que um serviço não fica pronto
- **THEN** o resultado final falha

### Requirement: Caminho do pedido verificado
O CI SHALL verificar o caminho do pedido, do site ao app, quando mudar qualquer parte dele: site, BFF, backend, app ou o que eles compartilham.

#### Scenario: Mudança só no app
- **WHEN** o pull request altera só o app
- **THEN** o CI sobe o ambiente local e verifica o caminho do pedido

#### Scenario: Pedido que não chega
- **WHEN** um pedido se perde, se repete, aparece na loja errada ou atrasa
- **THEN** o resultado final falha
