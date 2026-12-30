# Spec Delta

## MODIFIED Requirements

### Requirement: Privacidade e peso das fontes
As interfaces SHALL usar as fontes guardadas no repositório, servidas pelo próprio produto, e MUST NOT chamar terceiros. Os arquivos baixados pelo navegador SHALL somar no máximo 60 KB, e o texto MUST aparecer com a fonte do sistema enquanto eles não chegam. O app SHALL levar as mesmas fontes dentro dele.

#### Scenario: Abertura do site
- **WHEN** o cliente abre o site da loja
- **THEN** as fontes vêm do mesmo endereço do site, e nenhum terceiro é chamado

#### Scenario: Fonte que não chega
- **WHEN** o arquivo da fonte demora ou falha
- **THEN** o texto continua legível com a fonte do sistema

#### Scenario: Fonte pesada demais
- **WHEN** os arquivos do navegador passam de 60 KB somados
- **THEN** o CI falha

#### Scenario: App sem internet
- **WHEN** o app abre sem internet
- **THEN** as letras são as da marca
