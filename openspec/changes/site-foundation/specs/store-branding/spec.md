# Spec Delta

## MODIFIED Requirements

### Requirement: Texto com a cor da loja
Texto e link na cor da loja SHALL ter contraste de pelo menos 4,5:1 em todos os fundos da página, usando a cor original quando ela já atende.

#### Scenario: Cor que não atende
- **WHEN** a cor da loja é clara demais para texto
- **THEN** o texto usa a variação mais próxima dela que atende

#### Scenario: Texto sobre o fundo suave da loja
- **WHEN** a cor atende nos fundos comuns, mas não sobre o fundo suave feito com ela
- **THEN** o texto usa a variação mais próxima que atende também nele
