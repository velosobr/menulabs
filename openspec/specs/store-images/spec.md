# store-images Specification

## Purpose

Permite que uma loja envie fotos e logo, e que o cliente as veja com carga leve, sem expor dados da loja nem de quem tirou a foto.

## Requirements

### Requirement: Formato decidido pelo conteúdo
O envio SHALL aceitar JPEG, PNG e WebP, reconhecidos pelo conteúdo. O nome e o tipo informados pelo cliente MUST NOT influenciar a decisão.

#### Scenario: Foto válida
- **WHEN** a loja envia uma foto em um dos três formatos
- **THEN** a resposta é 201, com o identificador e as versões da imagem

#### Scenario: Arquivo falso
- **WHEN** a loja envia uma página HTML com nome e tipo de JPEG
- **THEN** a resposta é 422, com `code` igual a `IMAGE_INVALID`, e nada é guardado

#### Scenario: Formato não aceito
- **WHEN** a loja envia um GIF ou um SVG
- **THEN** a resposta é 422, com `code` igual a `IMAGE_INVALID`

#### Scenario: Conteúdo corrompido
- **WHEN** o arquivo começa como uma imagem e o resto não pode ser lido
- **THEN** a resposta é 422, com `code` igual a `IMAGE_INVALID`

### Requirement: Tamanho limitado
O envio SHALL recusar arquivos com mais de 15 MB e imagens com mais de 50.331.648 pixels ou com um lado maior que 12.000. As dimensões SHALL ser conferidas antes de a imagem ser aberta.

#### Scenario: Arquivo grande
- **WHEN** a loja envia um arquivo de 16 MB
- **THEN** a resposta é 413, com `code` igual a `CONTENT_TOO_LARGE`

#### Scenario: Imagem que explode ao abrir
- **WHEN** um arquivo de poucos KB declara dimensões acima do limite
- **THEN** a resposta é 422, com `code` igual a `IMAGE_INVALID`, sem que a imagem seja aberta

#### Scenario: Metadado que explode ao abrir
- **WHEN** uma imagem pequena traz um metadado compactado que ocuparia gigabytes
- **THEN** o metadado não é descompactado

#### Scenario: Arquivo cortado
- **WHEN** o arquivo termina antes do fim da imagem
- **THEN** ele é recusado ou aberto em poucos segundos, sem impedir o envio de outras lojas

### Requirement: Versões leves
Cada imagem SHALL ter versões em WebP com até 320, 640, 960 e 1280 pixels de largura, da menor para a maior, sem nunca ampliar a original. Uma versão que passe do peso previsto para a sua largura SHALL ser gravada com qualidade menor, até um mínimo.

#### Scenario: Foto de celular
- **WHEN** a loja envia uma foto de 4000 por 3000
- **THEN** a imagem tem as quatro larguras, com a proporção original

#### Scenario: Imagem pequena
- **WHEN** a loja envia uma imagem de 500 de largura
- **THEN** as versões têm 320 e 500 de largura

#### Scenario: Fundo transparente
- **WHEN** a loja envia um logo com fundo transparente
- **THEN** as versões mantêm a transparência

### Requirement: Nenhum metadado guardado
As versões MUST NOT conter metadados do arquivo enviado, como localização, aparelho e data. O arquivo original MUST NOT ser guardado. A posição e as cores da foto SHALL ser mantidas na própria imagem.

#### Scenario: Foto com localização
- **WHEN** a loja envia uma foto com as coordenadas de onde foi tirada
- **THEN** nenhuma versão traz as coordenadas nem outro metadado

#### Scenario: Foto tirada com o celular em pé
- **WHEN** a posição da foto está só no metadado
- **THEN** as versões aparecem na posição certa

### Requirement: Entrega pública sem identificar a loja
Qualquer pessoa SHALL poder ler uma versão pelo endereço dela, no mesmo endereço do site. O endereço MUST NOT conter dado da loja nem poder ser previsto, e SHALL poder ficar em cache por um ano, porque o conteúdo nunca muda.

#### Scenario: Cliente sem conta
- **WHEN** o navegador pede uma versão que existe
- **THEN** recebe a imagem, com o tipo certo e a permissão de cache

#### Scenario: Endereço inexistente
- **WHEN** alguém pede uma imagem ou largura que não existe
- **THEN** a resposta é 404, sem dizer o motivo e sem permissão de cache

### Requirement: Limite por loja
Uma loja SHALL ter no máximo 300 imagens, contadas também as que ainda não estão em uso. O limite MUST valer para envios simultâneos.

#### Scenario: Limite atingido
- **WHEN** uma loja com 300 imagens envia mais uma
- **THEN** a resposta é 422, com `code` igual a `IMAGE_LIMIT_REACHED`, e nada é guardado

#### Scenario: Outra loja
- **WHEN** uma loja atingiu o limite
- **THEN** as outras continuam enviando

### Requirement: Imagem usada só pela própria loja
Um módulo SHALL declarar as imagens que usa. Declarar uma imagem que não é da loja MUST falhar da mesma forma que uma que não existe.

#### Scenario: Imagem de outra loja
- **WHEN** um produto tenta usar a imagem de outra loja
- **THEN** a operação falha, igual à de um identificador inexistente

### Requirement: Imagem sem uso removida
Uma imagem sem nenhum uso há mais de 24 horas SHALL ser removida, com todos os arquivos. Uma imagem em uso MUST NOT ser removida.

#### Scenario: Foto trocada
- **WHEN** um produto troca de foto
- **THEN** a anterior continua disponível por 24 horas e depois é removida

#### Scenario: Envio abandonado
- **WHEN** uma imagem enviada não é usada em 24 horas
- **THEN** ela é removida e deixa de contar no limite

#### Scenario: Dois usos
- **WHEN** uma imagem está em dois lugares e sai de um
- **THEN** ela continua disponível

#### Scenario: Falha ao apagar o arquivo
- **WHEN** o armazenamento falha durante a remoção
- **THEN** a imagem não volta a poder ser usada, e a remoção é tentada de novo
