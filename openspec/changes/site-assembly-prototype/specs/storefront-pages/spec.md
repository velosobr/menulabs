# Spec Delta

## ADDED Requirements

### Requirement: Peso da animação
A animação de um produto, somando código e desenho, SHALL ter no máximo 10 KB comprimidos, além dos limites da página. A página MUST respeitar o mesmo limite de tempo com e sem ela.

#### Scenario: Animação pesada demais
- **WHEN** o código e o desenho somam mais de 10 KB comprimidos
- **THEN** o CI falha

#### Scenario: Primeira visita com animação
- **WHEN** o CI abre a página do produto com a rede e o processador limitados, com e sem animação
- **THEN** as duas ficam utilizáveis em até 3 segundos, ou o CI falha
