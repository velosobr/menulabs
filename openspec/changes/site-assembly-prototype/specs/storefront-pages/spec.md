# Spec Delta

## MODIFIED Requirements

### Requirement: Peso e tempo da página
Os scripts de uma página SHALL somar no máximo 30 KB comprimidos, e o estilo no máximo 15 KB. A página MUST ficar utilizável em até 3 segundos em um celular intermediário com 4G.

#### Scenario: Script pesado demais
- **WHEN** os scripts passam de 30 KB comprimidos
- **THEN** o CI falha

#### Scenario: Primeira visita em 4G simulado
- **WHEN** o CI abre a página com a rede e o processador limitados, sem nada em cache
- **THEN** ela fica utilizável em até 3 segundos, ou o CI falha

#### Scenario: Segunda visita
- **WHEN** o cliente volta à página
- **THEN** fontes, estilo e scripts que não mudaram não são baixados de novo
