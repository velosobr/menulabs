# Licensing

Copyright (C) 2026 Lino Veloso

MenuLabs uses two licenses, depending on the area of the repository.

| Area | Path | License |
|---|---|---|
| Backend | `backend/` | [AGPL-3.0-only](LICENSE) |
| BFF | `bff/` | [AGPL-3.0-only](LICENSE) |
| Storefront | `storefront/` | [AGPL-3.0-only](LICENSE) |
| Web dashboard | `web/` | [AGPL-3.0-only](LICENSE) |
| Dashboard app | `app/` | [Apache-2.0](LICENSES/Apache-2.0.txt) |
| Shared module | `shared/` | [Apache-2.0](LICENSES/Apache-2.0.txt) |
| Rules in TypeScript | `rules-ts/` | [Apache-2.0](LICENSES/Apache-2.0.txt) |
| Domain examples | `domain-examples/` | [Apache-2.0](LICENSES/Apache-2.0.txt) |
| Design tokens | `design/` | [Apache-2.0](LICENSES/Apache-2.0.txt) |
| API contract | `api-contract/` | [Apache-2.0](LICENSES/Apache-2.0.txt) |

Some of these directories do not exist yet. They are listed so the license is clear from their first commit.

## Everything else

Files outside these areas are licensed under [AGPL-3.0-only](LICENSE), unless the file or its directory states another license.

The OpenSpec skills in `.agents/skills/` come from [OpenSpec](https://github.com/Fission-AI/OpenSpec) and keep their MIT license.

The photos embedded in `docs/design/` come from Unsplash and keep the [Unsplash License](https://unsplash.com/license). They illustrate the design and are not part of the product.

The Lucide icons in `storefront/icons/` and `web/src/core/ui/Icon.tsx` keep their ISC license.

The Gabarito and Figtree fonts in `design/fonts/` keep their SIL Open Font License 1.1.

The Apache-2.0 license of `design/` does not grant permission to use the MenuLabs name or symbol as a trademark.

## Dependencies between areas

AGPL-3.0 areas may use code from Apache-2.0 areas. Apache-2.0 areas must not depend on AGPL-3.0 areas.
