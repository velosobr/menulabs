# store-branding Specification

## Purpose

Define como a cor, o nome e o logo de uma loja aparecem no site, para que qualquer cor escolhida continue legível.

## Requirements

### Requirement: Cor da loja
O sistema SHALL aceitar a cor da loja no formato `#RRGGBB`, com letras maiúsculas ou minúsculas, e usar a cor padrão quando a loja não informar nenhuma.

#### Scenario: Formato inválido
- **WHEN** a cor não está no formato `#RRGGBB`
- **THEN** ela é recusada com `BRAND_COLOR_INVALID`

#### Scenario: Loja sem cor
- **WHEN** a loja não informou uma cor
- **THEN** a regra usa `#17202A`

### Requirement: Botão com a cor da loja
O fundo do botão principal SHALL ser exatamente a cor da loja, com texto branco quando o contraste for de pelo menos 4,5:1 e preto nos demais casos.

#### Scenario: Cor escura
- **WHEN** a cor da loja é `#5A1846`
- **THEN** o texto do botão é branco

#### Scenario: Cor clara
- **WHEN** a cor da loja é `#FFD600`
- **THEN** o texto do botão é preto

#### Scenario: Botão parecido com o fundo da página
- **WHEN** a cor da loja tem contraste menor que 3:1 com algum fundo da página
- **THEN** o botão ganha um contorno com contraste de pelo menos 3:1 em todos eles

### Requirement: Texto com a cor da loja
Texto e link na cor da loja SHALL ter contraste de pelo menos 4,5:1 em todos os fundos da página, usando a cor original quando ela já atende.

#### Scenario: Cor que não atende
- **WHEN** a cor da loja é clara demais para texto
- **THEN** o texto usa a variação mais próxima dela que atende

#### Scenario: Texto sobre o fundo suave da loja
- **WHEN** a cor atende nos fundos comuns, mas não sobre o fundo suave feito com ela
- **THEN** o texto usa a variação mais próxima que atende também nele

### Requirement: Foco e erro independentes da marca
O indicador de foco SHALL usar uma cor fixa, e uma mensagem de erro MUST ter ícone e texto, para não depender só da cor.

#### Scenario: Cor da loja igual à de erro
- **WHEN** a cor da loja é igual à cor de erro
- **THEN** a cor da loja não muda, e o erro continua reconhecível pelo ícone e pelo texto

### Requirement: Logo da loja
O logo SHALL aparecer inteiro sobre uma placa branca, sem corte, distorção ou mudança de cor.

#### Scenario: Loja sem logo
- **WHEN** a loja não enviou um logo
- **THEN** o site mostra o nome em texto e um monograma com as iniciais da primeira e da última palavra

#### Scenario: Nome sem letra nem número
- **WHEN** o nome da loja não tem letra nem número
- **THEN** o site mostra só o nome, sem monograma

### Requirement: Crédito da plataforma
O site da loja SHALL citar a MenuLabs somente no rodapé, com link para o código-fonte.

#### Scenario: Site aberto pelo cliente
- **WHEN** o cliente abre o site da loja
- **THEN** o topo mostra só a marca da loja, e o rodapé mostra "Feito com MenuLabs, de código aberto"

### Requirement: Foto de capa
A loja SHALL poder ter uma foto de capa no topo do site, e a ausência dela MUST NOT deixar espaço vazio.

#### Scenario: Loja sem capa
- **WHEN** a loja não enviou uma foto de capa
- **THEN** o topo usa a cor da loja

#### Scenario: Capa que não carrega
- **WHEN** a foto de capa falha ao carregar
- **THEN** o topo usa a cor da loja, e o restante da página não muda de lugar
