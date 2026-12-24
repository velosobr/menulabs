# Imagens

| | |
|---|---|
| ID | `be-media` |
| Área | Backend |
| Tamanho | S |
| Onda | 4 |
| Depende de | `be-tenant-isolation` (isolamento por loja e base de testes de invasão) |
| Libera | `be-store-profile` |
| Requisitos do PRD | SEG-06 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Envio de imagens com validação de tipo e tamanho e armazenamento atrás de uma interface.

## Dentro do escopo
- Envio com validação de tipo e tamanho
- Armazenamento atrás de uma interface, local por enquanto
- Versões menores para carga rápida
- Limite de uso justo por loja

## Fora do escopo
- Armazenamento publicado (`deploy`)
- Telas de envio (`web-product-editor`, `web-store-identity`)

## Parte de
- `be-tenant-isolation`: isolamento por loja e base de testes de invasão.

## Entrega para os próximos
- Envio e entrega de imagens.

## Pronto quando
- Uma imagem válida é gravada e servida localmente, e arquivos inválidos são recusados.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Swagger com uma foto aceita e um arquivo falso recusado.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Monólito modular em Spring Boot com Kotlin e Postgres, sem microsserviços.
- Módulos não dependem uns dos outros. A consulta de preços usa uma interface em `:common`.
- Todo dado de negócio é isolado por loja, com Row Level Security.

## Perguntas em aberto para a sessão do chunk
- Quais tamanhos e formatos gerar?
- Como remover imagens sem uso?
