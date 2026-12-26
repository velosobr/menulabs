# MenuLabs

White-label food delivery for small businesses. Free, open source, with no commission and no order limit.

Any small food business can create its own delivery page, with its own brand, and share it as a link on WhatsApp. Customers order from a lightweight website, and the store owner handles orders from a web dashboard or an app.

## Status

Early development. There is no application to run yet: the repository has the plan, the architecture decisions, the build and the local database. The first pilot store is Açaí do Brunão, in Brazil.

## What is being built

| Product | For | Technology |
|---|---|---|
| Storefront | Customers | HTML rendered in Kotlin, with TypeScript in the browser |
| Web dashboard | Store owners | React and TypeScript |
| Dashboard app | Store owners | Kotlin Multiplatform and Compose Multiplatform, for Android and desktop |
| BFF | All clients | Spring Boot and Kotlin |
| Backend | BFF | Spring Boot and Kotlin, as a modular monolith, with PostgreSQL |

## Getting started

You need Git, Docker, and Java 17 or later to start Gradle. Gradle downloads the Java version that the code uses.

```sh
git clone https://github.com/velosobr/menulabs.git
cd menulabs
git config core.hooksPath .githooks
```

The last command activates a hook that blocks commits containing secrets. It runs faster with [Gitleaks](https://github.com/gitleaks/gitleaks#installing) installed, and uses Docker otherwise.

### Local environment

```sh
docker compose up --wait
```

This starts PostgreSQL and returns when it is ready:

| Setting | Value |
|---|---|
| Host and port | `127.0.0.1:5432` |
| Database, user and password | `menulabs` |

These credentials are for local development only. If port 5432 is in use, choose another one:

```sh
MENULABS_POSTGRES_PORT=5433 docker compose up --wait
```

To stop the environment and keep the data:

```sh
docker compose down
```

To stop it and **delete all local data**:

```sh
docker compose down --volumes
```

### Build

```sh
./gradlew build
```

The build runs the tests and checks that each area of the repository only depends on the areas it is allowed to use.

## Documentation

- [Architecture decisions](docs/decisions/index.md)
- [Product requirements](PRD.md) (in Portuguese)
- [Project breakdown](docs/breakdown/OVERVIEW.md) (in Portuguese)
- [Contributing](CONTRIBUTING.md)
- [Security policy](SECURITY.md)

## License

The backend, BFF, storefront and web dashboard are licensed under AGPL-3.0. The dashboard app, shared module and API contract are licensed under Apache-2.0. See [LICENSING.md](LICENSING.md) for details.
