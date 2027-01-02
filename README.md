# MenuLabs

White-label food delivery for small businesses. Open source, with one affordable plan, no commission and no order limit.

Any small food business can create its own delivery page, with its own brand, and share it as a link on WhatsApp. Customers order from a lightweight website, and the store owner handles orders from a web dashboard or an app.

## Status

Early development. The backend registers store owners, saves a minimal pickup order and sends it to a live channel. The BFF receives the order of the customer, shows it live to the dashboard and opens a sample store page, for two fictional stores that only exist locally. The first pilot store is Açaí do Brunão, in Brazil.

## What is being built

| Product | For | Technology |
|---|---|---|
| Storefront | Customers | HTML rendered in Kotlin, with TypeScript in the browser |
| Web dashboard | Store owners | React and TypeScript |
| Dashboard app | Store owners | Kotlin Multiplatform and Compose Multiplatform, for Android and desktop |
| BFF | All clients | Spring Boot and Kotlin |
| Backend | BFF | Spring Boot and Kotlin, as a modular monolith, with PostgreSQL |

## Getting started

You need Git and Docker. To work on the code, you also need Java 17 or later to start Gradle, which downloads the Java version that the code uses, and Node 24, which builds the styles and scripts of the storefront.

```sh
git clone https://github.com/velosobr/menulabs.git
cd menulabs
git config core.hooksPath .githooks
```

The last command activates a hook that blocks commits containing secrets. It runs faster with [Gitleaks](https://github.com/gitleaks/gitleaks#installing) installed, and uses Docker otherwise.

### Local environment

To run everything, without Java or Node on your machine:

```sh
docker compose --profile full up --build --wait
```

The first run downloads the dependencies and takes a few minutes. When it returns, the backend and the BFF are ready:

| Address | Content |
|---|---|
| <http://127.0.0.1:8081/brasa-27> | Sample page of a store with its own color |
| <http://127.0.0.1:8081/brasa-27/products/acai-no-copo> | Sample product, with the price of each choice |
| <http://127.0.0.1:8081/massa-da-praca> | Sample page of a store that did not choose a color |
| <http://127.0.0.1:8081/actuator/health> | Health of the BFF, which also asks the backend |
| <http://127.0.0.1:8080/actuator/health/readiness> | Health of the backend |
| <http://127.0.0.1:8080/swagger-ui/index.html> | Internal API of the backend |
| <http://127.0.0.1:8025> | Mailbox with every e-mail that the backend sends. None leaves your machine |

Until the menus exist, every store sells the same sample products locally. To see an order arrive live, follow a store in one terminal:

```sh
curl -N "http://127.0.0.1:8081/api/stores/b0a5a270-0000-4000-8000-000000000027/order-changes/stream?after=0"
```

And place an order in another:

```sh
curl http://127.0.0.1:8081/api/storefront/stores/brasa-27/orders \
  -H 'Content-Type: application/json' \
  -H "Idempotency-Key: $(uuidgen)" \
  -d '{"items":[{"productId":"x-salada","options":[],"quantity":1}],"fulfillment":"PICKUP","payment":{"method":"CARD"},"expectedTotal":2200,"customer":{"name":"Test Customer","phone":"+5511900000000"}}'
```

To measure how long an order takes to arrive, and check the answers against the client contract, with Java:

```sh
./gradlew :bff:localEnvironmentTest
```

To work on the backend, start only PostgreSQL and the mailbox, and run the application with Gradle:

```sh
docker compose up --wait
./gradlew :backend:app:bootRun
```

The BFF needs the backend running, and starts in another terminal:

```sh
./gradlew :bff:bootRun
```

PostgreSQL uses these settings:

| Setting | Value |
|---|---|
| Host and port | `127.0.0.1:5432` |
| Database | `menulabs` |
| Administrator, user and password | `postgres` |
| User and password of the migrations | `menulabs_owner` |
| User and password of the application | `menulabs_app` |

The users are created with the database. If your local database was created before them, the backend cannot connect: delete it as shown below.

The local environment does not check who reads the orders of a store yet. [Contributing](CONTRIBUTING.md#accounts-and-access) shows how to turn the check on.

These credentials are for local development only. If port 5432, 8080, 8081, 8025 or 1025 is in use, choose another one. The last two are of the mailbox, `MENULABS_MAILBOX_PORT` and `MENULABS_SMTP_PORT`:

```sh
MENULABS_POSTGRES_PORT=5433 MENULABS_BACKEND_PORT=8090 MENULABS_BFF_PORT=8091 docker compose --profile full up --build --wait
```

To stop the environment and keep the data:

```sh
docker compose --profile full down
```

To stop it and **delete all local data**:

```sh
docker compose --profile full down --volumes
```

### Build

```sh
./gradlew build
```

The build runs the tests and checks that each area of the repository only depends on the areas it is allowed to use. The backend tests start their own PostgreSQL, so Docker must be running.

## Documentation

- [Architecture decisions](docs/decisions/index.md)
- [Product requirements](PRD.md) (in Portuguese)
- [Project breakdown](docs/breakdown/OVERVIEW.md) (in Portuguese)
- [Design](docs/design/README.md) (in Portuguese)
- [Contributing](CONTRIBUTING.md)
- [Security policy](SECURITY.md)

## License

The backend, BFF, storefront and web dashboard are licensed under AGPL-3.0. The dashboard app, shared module and API contract are licensed under Apache-2.0. See [LICENSING.md](LICENSING.md) for details.
