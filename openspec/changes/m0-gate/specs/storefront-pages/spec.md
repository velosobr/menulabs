# Spec Delta

## ADDED Requirements

### Requirement: Tempo medido em celular real
O projeto SHALL oferecer um comando que mede, em um celular Android conectado, o tempo até as páginas da loja, do produto e do pedido ficarem utilizáveis na primeira visita, com a rede limitada como a do CI.

#### Scenario: Celular conectado
- **WHEN** a pessoa roda o comando com um celular conectado
- **THEN** ele mostra o aparelho e o tempo de cada página ao lado da meta, e falha se alguma passar dela

#### Scenario: Só emulador
- **WHEN** só há um emulador conectado
- **THEN** o comando recusa medir, a menos que a pessoa peça um ensaio, e o resultado do ensaio fica identificado

#### Scenario: Navegador pessoal
- **WHEN** o navegador do celular tem outras abas abertas
- **THEN** o comando usa só a aba que abriu, não lê as outras e fecha a sua no fim
