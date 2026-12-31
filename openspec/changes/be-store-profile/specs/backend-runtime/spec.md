# Spec Delta

## MODIFIED Requirements

### Requirement: Armazenamento de imagens obrigatório
O backend SHALL exigir na subida o local onde as imagens ficam e o endereço público do site, usado nas imagens e nos links das lojas. O ambiente local SHALL trazer os dois prontos e preservar as imagens entre execuções.

#### Scenario: Subida sem a configuração
- **WHEN** o backend sobe fora do ambiente local sem um dos dois
- **THEN** a subida falha com uma mensagem que diz o que falta

#### Scenario: Reinício do ambiente local
- **WHEN** a pessoa para o ambiente e o sobe de novo
- **THEN** as imagens enviadas antes continuam disponíveis
