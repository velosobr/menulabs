# Marca e divulgação

| | |
|---|---|
| ID | `web-store-identity` |
| Área | Painel web (React) |
| Tamanho | S |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia), `web-design-system` (tema e componentes React responsivos) |
| Libera | `web-onboarding` |
| Requisitos do PRD | LOJ-02, CAR-08 |

## Unidades do inventário
- Marca da loja
- Compartilhar

## Objetivo
Nome, logo, cor e link da loja, opção de ligar ou desligar a montagem animada e QR code para compartilhar.

## Dentro do escopo
- Nome, logo, cor, foto de capa e link
- Ligar e desligar a montagem animada, com exemplo de cada modo
- QR code e compartilhamento do link

## Fora do escopo
- Domínio próprio (Pro)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.
- `web-design-system`: tema e componentes React responsivos.

## Entrega para os próximos
- Marca e divulgação da loja.

## Pronto quando
- A marca é alterada, a montagem animada é ligada e desligada e o QR code abre o link da loja.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Prints da marca aplicada, da opção de montagem ligada e desligada e do QR code.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- React com as 16 telas do painel, responsivo, porque também atende quem usa iPhone.
- Login por e-mail e senha.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- O QR code sai pronto para imprimir?
