# Publicação

| | |
|---|---|
| ID | `deploy` |
| Área | Infraestrutura e qualidade |
| Tamanho | M |
| Onda | 17 |
| Depende de | `purchase-security-review` (compra atacada, corrigida e testada) |
| Libera | `backup` |
| Requisitos do PRD | SEG-03, NF-09 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Escolha do provedor, ambiente, segredos, HTTPS, imagens, monitoramento e entrega contínua.

## Dentro do escopo
- Escolha do provedor e ADR 7
- Ambiente, HTTPS, segredos e domínio
- Armazenamento de imagens e provedor de e-mail
- Monitoramento e alertas
- Entrega contínua com reversão
- Pasta, disco ou serviço para as imagens, atrás de `ImageFiles` (ADR 0015), e `MENULABS_MEDIA_DIRECTORY` e `MENULABS_STOREFRONT_URL`. Com uma CDN, `img-src` do site também muda
- Provedor de e-mail por SMTP, com as variáveis listadas em `be-account-recovery`. Comparação em `openspec/changes/archive/`, na mudança `be-account-recovery`
- Memória do backend: duas imagens do tamanho máximo ao mesmo tempo ocupam cerca de 700 MB
- Endereço do painel separado do das lojas, e a lista de proxies confiáveis do BFF

## Fora do escopo
- Backup (`backup`)

## Parte de
- `purchase-security-review`: compra atacada, corrigida e testada.

## Entrega para os próximos
- Ambiente publicado e entrega contínua.

## Pronto quando
- Uma versão chega ao ambiente publicado pelo pipeline e pode ser revertida.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Endereço público funcionando e log de uma publicação e de uma reversão.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Desenvolvimento local primeiro. A publicação é uma etapa própria no fim.
- Monorepo com código, commits e README principal em inglês.

## Perguntas em aberto para a sessão do chunk
- Qual o limite mensal de gasto?
- VPS, PaaS ou nuvem grande?
- O nome MenuLabs está livre como marca e domínio?
- Vale trocar o processador de imagens? Fazer antes um experimento separado, fora do produto, com três candidatos: Rust, Blood e `libvips`.
  - Motivo: o atual, em Kotlin, ocupa até 335 MB por imagem no pior caso (`openspec/changes/archive/2026-12-31-be-media/design.md`). Isso pesa no tamanho e no preço do servidor.
  - Medir em todos, com as mesmas fotos e o mesmo limite de memória: pico de memória, tempo por foto, peso e qualidade das versões geradas.
  - Manter as regras do ADR 0015: formatos, limites, larguras, metadados removidos e arquivos falsos recusados.
  - Só trocar se o ganho reduzir o custo do servidor e compensar mais uma linguagem no build e no CI. A troca pede um ADR novo.
  - Blood saiu em dezembro de 2026 e ainda é pré-alfa: o verificador de memória ainda aceita alguns programas inseguros, e este código lê arquivo de desconhecido. Por enquanto serve só para o estudo.
  - Conferir antes de começar em Blood: se há leitor de JPEG, PNG e WebP, ou se dá para chamar bibliotecas em C.

## Para esta sessão, de `be-admin`
- `MENULABS_ADMIN_ACCOUNT_IDS` no backend. O script fala com o backend por um túnel SSH, e a porta do backend nunca fica pública.
- O log traz uma cópia de cada operação administrativa. Guardá-lo fora do servidor do banco protege o registro de quem administra o banco.
