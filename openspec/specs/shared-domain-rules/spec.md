# shared-domain-rules Specification

## Purpose

Garante que backend e app usem a mesma implementação das regras de preço e de estados.

## Requirements

### Requirement: Implementação única em Kotlin
O preço do produto, o total do pedido, as transições de estado, as cores da loja e o monograma SHALL ter uma única implementação em Kotlin, usada pelas aplicações em Kotlin que precisam deles.

#### Scenario: Mesma escolha no app e no backend
- **WHEN** o app e o backend recebem a mesma escolha, o mesmo cardápio e a mesma configuração
- **THEN** os dois chegam ao mesmo resultado ou aos mesmos erros

#### Scenario: Cor da loja
- **WHEN** uma aplicação em Kotlin precisa das cores de uma loja
- **THEN** ela obtém o resultado previsto nos exemplos do domínio

### Requirement: Exemplos como testes
Cada caso dos arquivos de exemplo cobertos SHALL rodar como um teste identificado.

#### Scenario: Caso que diverge
- **WHEN** a implementação dá um resultado diferente do exemplo
- **THEN** o CI falha e mostra o identificador do caso

#### Scenario: Arquivo de exemplo novo
- **WHEN** um arquivo entra em `domain-examples/` sem ser coberto nem declarado como de outro módulo
- **THEN** o CI falha

### Requirement: Erros juntos
Uma escolha inválida SHALL devolver todos os erros avaliáveis, cada um com código, caminho e parâmetros, sem lançar exceção.

#### Scenario: Dois problemas na mesma escolha
- **WHEN** uma escolha tem uma opção esgotada e um grupo abaixo do mínimo
- **THEN** os dois erros são devolvidos

### Requirement: Build do backend independente do app
O build do backend SHALL funcionar sem o SDK do Android.

#### Scenario: Máquina sem SDK do Android
- **WHEN** o backend é compilado em uma máquina sem o SDK do Android
- **THEN** o build termina com sucesso

### Requirement: Mesmos exemplos no navegador
A prévia do total do pedido no navegador SHALL rodar todos os casos de total do pedido que a implementação em Kotlin roda, com os mesmos resultados.

#### Scenario: Total diferente do Kotlin
- **WHEN** a prévia dá um total ou um erro diferente do exemplo
- **THEN** o CI falha e mostra o identificador do caso
