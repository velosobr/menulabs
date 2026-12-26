# product-pricing Specification

## Purpose

Define como o cliente escolhe tamanho e opções de um produto e como essa escolha vira preço, com o mesmo resultado com ou sem montagem animada.

## Requirements

### Requirement: Limites do grupo de opções
O sistema SHALL aceitar uma escolha somente quando a soma das quantidades em cada grupo respeitar o mínimo e o máximo do grupo.

#### Scenario: Abaixo do mínimo
- **WHEN** o cliente escolhe menos unidades que o mínimo do grupo
- **THEN** a escolha é recusada com `GROUP_BELOW_MIN`

#### Scenario: Acima do máximo
- **WHEN** o cliente escolhe mais unidades que o máximo do grupo
- **THEN** a escolha é recusada com `GROUP_ABOVE_MAX`

### Requirement: Repetição de opção
O sistema SHALL aceitar mais de uma unidade da mesma opção somente em grupos que permitem repetição.

#### Scenario: Repetição permitida
- **WHEN** o cliente escolhe duas unidades da mesma opção em um grupo que permite repetição
- **THEN** as duas contam para os limites e para os inclusos

#### Scenario: Repetição não permitida
- **WHEN** o cliente escolhe duas unidades da mesma opção em um grupo que não permite repetição
- **THEN** a escolha é recusada com `OPTION_NOT_REPEATABLE`

### Requirement: Unidades inclusas
Cada grupo SHALL poder incluir uma quantidade de unidades sem custo. As unidades escolhidas de maior preço MUST ser as inclusas, e as demais, cobradas pelo próprio preço.

#### Scenario: Mais unidades que as inclusas
- **GIVEN** um grupo com 3 unidades inclusas
- **WHEN** o cliente escolhe opções de R$ 2, R$ 2, R$ 3 e R$ 5
- **THEN** o grupo acrescenta R$ 2 ao preço

#### Scenario: Ordem de escolha
- **WHEN** as mesmas opções são escolhidas em outra ordem
- **THEN** o preço é o mesmo

### Requirement: Tamanho do produto
Um produto com tamanhos SHALL exigir exatamente um. O tamanho define o preço base e pode ajustar mínimo, máximo e unidades inclusas de cada grupo.

#### Scenario: Tamanho não escolhido
- **WHEN** o cliente não escolhe o tamanho de um produto que tem tamanhos
- **THEN** a escolha é recusada com `VARIANT_REQUIRED`

#### Scenario: Limites do tamanho
- **GIVEN** um tamanho que ajusta o máximo de um grupo
- **WHEN** o cliente escolhe esse tamanho
- **THEN** vale o máximo ajustado, e não o do grupo

### Requirement: Disponibilidade
O sistema SHALL recusar produto, tamanho ou opção esgotados ou inexistentes. Um produto cujo grupo obrigatório não pode mais atingir o mínimo MUST ficar indisponível.

#### Scenario: Opção esgotada
- **WHEN** a escolha contém uma opção esgotada
- **THEN** ela é recusada com `OPTION_UNAVAILABLE`

#### Scenario: Grupo obrigatório sem opções suficientes
- **GIVEN** um grupo com mínimo 2, sem repetição, com uma só opção disponível
- **WHEN** o cliente escolhe o produto
- **THEN** o produto é recusado com `PRODUCT_UNAVAILABLE`

### Requirement: Mesmo preço nos dois modos de montagem
Opções, limites e preço SHALL ser os mesmos na montagem animada e na simples.

#### Scenario: Animação desligada
- **WHEN** a mesma escolha é feita com a montagem animada e com a simples
- **THEN** o preço e os erros são iguais
