# Design

## Context

- Ver `proposal.md` para a motivação. O contrato já tem `uploadImage`, `Image` com várias larguras, `IMAGE_INVALID` e `IMAGE_LIMIT_REACHED`.
- As páginas do site só aceitam imagens do próprio endereço (`img-src 'self'`), e só o BFF é público.
- Os espaços no site: capa com a largura da tela, foto do produto com 104 px e logo com 88 px. Um celular comum mostra de 2,6 a 3 pontos por px, então a capa pede cerca de 1080.
- Nenhum módulo usa imagens ainda. `be-store-profile` é o primeiro.
- Não existe tabela de lojas até `be-store-profile`.

## Goals / Non-Goals

**Goals:**
- Um arquivo malicioso não chega ao disco nem a outra pessoa.
- O peso das fotos é previsível, qualquer que seja o envio.
- Trocar o armazenamento em `deploy` não muda nada fora de uma classe.

**Non-Goals:**
- Recortar ou editar a foto.
- Guardar o original para gerar versões novas no futuro. A de 1280 serve de base.

## Decisions

### D1. Redesenhar em vez de limpar

O arquivo é aberto, e só os pontos da imagem seguem adiante. Isso elimina de uma vez localização, conteúdo escondido e arquivos que são duas coisas ao mesmo tempo. Remover só os metadados conhecidos deixaria passar os desconhecidos.

A posição da foto e o perfil de cor somem junto, então são aplicados antes.

### D2. Entrada: JPEG, PNG e WebP

O leitor é escolhido pelos primeiros bytes, em uma lista fechada, sem perguntar ao Java quem sabe abrir. JPEG e PNG usam o leitor do Java, e WebP usa o TwelveMonkeys, escrito em Java.

HEIC fica de fora: o navegador do iPhone já o converte para JPEG quando a página pede JPEG. `web-product-editor` precisa pedir esses três tipos no campo de arquivo. GIF e SVG não são fotos, e SVG pode trazer código.

15 MB cobrem fotos de 48 e 50 MP. O limite de pixels, 8192 por 6144, é o maior de um celular comum.

### D3. Saída: WebP

Medido com as mesmas bibliotecas e qualidade 75, em duas fotos de comida em domínio público:

| Largura | WebP | JPEG |
|---|---|---|
| 320 | 6 e 15 KB | 11 e 18 KB |
| 640 | 17 e 53 KB | 31 e 64 KB |
| 960 | 28 e 89 KB | 57 e 122 KB |
| 1280 | 45 e 185 KB | 93 e 234 KB |

WebP também guarda transparência com perda. Um logo ou produto recortado em PNG pesaria várias vezes mais. O custo é um codificador nativo. Ele só recebe pontos que o backend já redesenhou, nunca o arquivo enviado. Foi conferido em Alpine, em arm64 e x86_64, e o CI passa a testá-lo dentro do contêiner.

AVIF foi descartado: é mais leve, mas não há codificador gratuito e mantido para Java.

### D4. Peso controlado

Cada versão pode ter até 120 bytes por pixel de largura: 38, 77, 115 e 154 KB. Se passar, é gravada de novo com qualidade 60 e depois 45. No 4G simulado do projeto, de 1,5 Mbps, a capa mais pesada leva cerca de 0,8 s para baixar, mais 0,56 s de ida e volta. Cabe na folga de 1,5 s, com pouca sobra. A medida de verdade é de `site-menu`.

### D5. Memória

As dimensões são lidas do cabeçalho antes de abrir. Uma foto muito maior que 1280 é aberta pulando pontos. No máximo duas imagens são processadas por vez. Quem espera mais de 3 s recebe 503.

O leitor de WebP trata o fim do arquivo como zeros e pode seguir por horas em um arquivo cortado de poucos bytes. Por isso a leitura falha depois de 100 tentativas além do fim. Sem isso, dois arquivos parariam o envio de todas as lojas.

Metadados não são lidos, porque um PNG pode trazer um texto que vira gigabytes. A única exceção é a posição da foto, no JPEG, que não é compactada.

### D6. Pasta atrás de uma interface

`ImageFiles` grava, lê e apaga pelo identificador e pela largura. No ambiente local é uma pasta, em um volume próprio do Docker.

Guardar no Postgres foi considerado: herdaria o isolamento e o backup, mas cresceria o banco com o que nunca é consultado e faria cada foto ocupar uma conexão.

Em `deploy` há três caminhos, sem mudar o resto: disco persistente com a mesma classe; uma segunda implementação para um serviço de arquivos; ou esse serviço com uma CDN. Só o último exige mudar `img-src` no site.

### D7. Endereço com o identificador da imagem, e só ele

`/images/{imagem}/{largura}.webp`, com um identificador aleatório de 122 bits. A leitura não consulta o banco: ou o arquivo existe, ou é 404. Não há como listar imagens nem saber de que loja são.

As fotos são públicas por natureza. Endereço assinado ou com prazo impediria o cache e não protegeria nada. Uma imagem enviada e ainda sem uso também abre para quem tiver o endereço, que só a loja recebeu.

O endereço completo é montado na leitura, a partir de `menulabs.media.public-url`. O banco não o guarda, então mudar de domínio não exige migração.

### D8. Uso declarado por quem usa

`StoreImages`, em `:common`, tem `useImages(loja, usadaPor, imagens)`, que troca o conjunto de imagens de um dono, como `profile` ou `product:<id>`. A mesma chamada confere se são da loja. Assim, esquecer de declarar o uso aparece no primeiro teste de quem grava uma imagem de outra loja.

A alternativa era a remoção perguntar a cada módulo o que ele usa. Um módulo que esquecesse de responder perderia as fotos.

Uma chave estrangeira dentro do schema `media` impede apagar imagem em uso, mesmo com um erro na regra.

### D9. Remoção em duas etapas, a cada hora

1. Em uma transação, a imagem sem uso há 24 h é marcada como removida. Daí em diante não pode ser usada nem conta no limite.
2. Os arquivos são apagados e, só então, a linha.

Uma queda no meio deixa a marca, e a próxima execução continua. No envio, a linha é gravada antes dos arquivos, então não existe arquivo sem linha.

As 24 h cobrem quem envia a foto e demora a salvar o produto, e páginas já abertas com a foto antiga. Um navegador que guardou a foto pode mostrá-la depois.

A remoção precisa abrir uma transação por loja (ADR 0008), e não há lista de lojas. `media.stores_with_images`, sem dado além do identificador, fica fora do isolamento com o motivo no teste. A linha dela também serve de trava para o limite.

### D10. 300 imagens por loja

Cobre 200 produtos com foto, logo, capa e trocas do dia. São cerca de 100 MB por loja no pior caso. Como imagem sem uso só sai depois de 24 h, o limite também contém quem envia sem parar.

## Risks / Trade-offs

- [O codificador nativo derruba o processo] → Só recebe imagens já redesenhadas, em dimensões limitadas. Trocar por JPEG é mudar uma classe.
- [JPEG em CMYK, comum em arte de gráfica, é recusado] → Raro. A tela explica que o arquivo não pôde ser lido.
- [PNG com perfil de cor diferente de sRGB fica um pouco menos vivo] → É o preço de não abrir metadados compactados.
- [Imagem animada vira parada] → Só o primeiro quadro é usado.
- [A prévia do WhatsApp pode não aceitar WebP] → `site-menu` testa em um aparelho. Se for preciso, o BFF ou o backend entrega uma versão em JPEG.
- [Banco e pasta podem divergir após restaurar um backup] → `backup` copia primeiro o banco, depois os arquivos. Pode sobrar arquivo sem linha, mas não imagem em uso sem arquivo.
- [Duas imagens de 50 MP ao mesmo tempo ocupam centenas de MB] → Medido: até 335 MB por imagem, no pior caso. Anotado em `deploy`.
