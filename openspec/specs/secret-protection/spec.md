# secret-protection Specification

## Purpose

Impede que senhas, chaves e tokens cheguem ao repositório público, com barreiras na máquina de quem desenvolve e no caminho até a `main`.

## Requirements

### Requirement: Commit com segredo é barrado
Com o hook ativado, o projeto SHALL impedir o commit quando o conteúdo preparado tiver um segredo reconhecido, informando o arquivo e a linha sem exibir o valor.

#### Scenario: Segredo no conteúdo preparado
- **GIVEN** o hook ativado e um segredo de teste no conteúdo preparado
- **WHEN** a pessoa tenta fazer o commit
- **THEN** o commit não é criado
- **AND** a mensagem mostra onde está o segredo, com o valor oculto

#### Scenario: Conteúdo limpo
- **GIVEN** o hook ativado e nenhum segredo no conteúdo preparado
- **WHEN** a pessoa faz o commit
- **THEN** o commit é criado

### Requirement: Verificação indisponível barra o commit
Com o hook ativado, o commit SHALL ser barrado quando a verificação não puder rodar, com instruções para resolver.

#### Scenario: Nenhuma ferramenta disponível
- **GIVEN** o hook ativado, sem o verificador instalado e sem o Docker em execução
- **WHEN** a pessoa tenta fazer o commit
- **THEN** o commit não é criado
- **AND** a mensagem explica como disponibilizar a verificação

### Requirement: Ativação do hook documentada
O README SHALL documentar um comando único que ativa a verificação em um clone.

#### Scenario: Clone novo
- **WHEN** a pessoa roda o comando de ativação documentado
- **THEN** os commits seguintes nesse clone passam pela verificação

### Requirement: Pull request com segredo é barrado
O CI SHALL falhar quando qualquer commit do pull request tiver um segredo reconhecido, mesmo que um commit posterior o remova.

#### Scenario: Segredo no estado final
- **WHEN** um pull request contém um segredo de teste
- **THEN** a verificação obrigatória falha e o merge fica bloqueado

#### Scenario: Segredo removido em commit posterior
- **GIVEN** um pull request que adiciona um segredo em um commit e o remove em outro
- **WHEN** o CI roda
- **THEN** a verificação obrigatória falha

### Requirement: Mesmas regras em todos os pontos
A verificação antes do commit e a do CI SHALL usar o mesmo arquivo de regras e exceções.

#### Scenario: Exceção cadastrada
- **GIVEN** um falso positivo registrado como exceção no arquivo de regras
- **WHEN** o hook e o CI verificam esse conteúdo
- **THEN** nenhum dos dois o aponta

### Requirement: Histórico verificado antes da abertura
O repositório MUST ter o histórico completo verificado, sem segredos pendentes, antes de se tornar público.

#### Scenario: Segredo no histórico
- **WHEN** a verificação do histórico encontra um segredo real
- **THEN** o repositório continua privado até o segredo ser revogado e o caso, resolvido
