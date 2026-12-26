# MenuLabs

White-label food delivery for small businesses. Free, open source, with no commission and no order limit.

Any small food business can create its own delivery page, with its own brand, and share it as a link on WhatsApp. Customers order from a lightweight website, and the store owner handles orders from a web dashboard or an app.

## Status

Early development. There is nothing to run yet: the repository has the plan, the architecture decisions and the project foundation. The first pilot store is Açaí do Brunão, in Brazil.

## What is being built

| Product | For | Technology |
|---|---|---|
| Storefront | Customers | HTML rendered in Kotlin, with TypeScript in the browser |
| Web dashboard | Store owners | React and TypeScript |
| Dashboard app | Store owners | Kotlin Multiplatform and Compose Multiplatform, for Android and desktop |
| BFF | All clients | Spring Boot and Kotlin |
| Backend | BFF | Spring Boot and Kotlin, as a modular monolith, with PostgreSQL |

## Getting started

You need Git, and either [Gitleaks](https://github.com/gitleaks/gitleaks#installing) or Docker.

```sh
git clone https://github.com/velosobr/menulabs.git
cd menulabs
git config core.hooksPath .githooks
```

The last command activates a hook that blocks commits containing secrets.

## Documentation

- [Architecture decisions](docs/decisions/index.md)
- [Product requirements](PRD.md) (in Portuguese)
- [Project breakdown](docs/breakdown/OVERVIEW.md) (in Portuguese)
- [Contributing](CONTRIBUTING.md)
- [Security policy](SECURITY.md)

## License

The backend, BFF, storefront and web dashboard are licensed under AGPL-3.0. The dashboard app, shared module and API contract are licensed under Apache-2.0. See [LICENSING.md](LICENSING.md) for details.
