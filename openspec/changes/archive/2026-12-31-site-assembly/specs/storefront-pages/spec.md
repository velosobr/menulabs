# Spec Delta

## MODIFIED Requirements

### Requirement: Fotos com carga leve
A página SHALL oferecer cada foto nos tamanhos disponíveis, baixar primeiro o que está na tela e deixar as outras para quando o cliente chegar perto delas. Uma foto que chega MUST NOT mudar nada de lugar.

#### Scenario: Muitos produtos com foto
- **WHEN** o CI abre, na primeira visita e em 4G simulado, uma loja com capa e 50 produtos com foto ou mais
- **THEN** ela fica utilizável em até 3 segundos, ou o CI falha

#### Scenario: Foto fora da tela
- **WHEN** a página abre e o cliente não rola
- **THEN** as fotos do fim do cardápio não são baixadas

#### Scenario: Foto do tamanho certo
- **WHEN** a página abre em um celular
- **THEN** cada foto vem no menor tamanho que serve para a tela

#### Scenario: Fotos pesadas demais
- **WHEN** as fotos da primeira tela pesam a ponto de a página passar de 3 segundos
- **THEN** o CI falha

#### Scenario: Página do produto com foto
- **WHEN** o CI abre, na primeira visita e em 4G simulado, a página de um produto com foto perto do peso máximo
- **THEN** ela fica utilizável em até 3 segundos, ou o CI falha
