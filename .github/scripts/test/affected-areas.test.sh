#!/bin/sh
set -u

script=$(cd "$(dirname "$0")/.." && pwd)/affected-areas.sh
everything='build-logic backend bff app shared api-contract design storefront web local-environment'
failures=0

expect() {
  name=$1
  expected=$2
  shift 2
  actual=$(printf '%s\n' "$@" | "$script" | tr '\n' ' ' | sed 's/ *$//')
  if [ "$actual" = "$expected" ]; then
    echo "ok   $name"
  else
    echo "FAIL $name: expected [$expected], got [$actual]"
    failures=$((failures + 1))
  fi
}

expect 'documentation only' '' docs/decisions/index.md openspec/changes/x/tasks.md README.md PRD.md LICENSE
expect 'agent instructions' '' .agents/skills/x/SKILL.md .claude/skills/x AGENTS.md
expect 'secret scanning rules' '' .gitleaks.toml .githooks/pre-commit
expect 'single area' 'backend' backend/app/build.gradle.kts
expect 'documentation inside an area' 'backend' backend/README.md
expect 'documentation and one area' 'web' docs/x.md web/package.json
expect 'session of the dashboard' 'web local-environment' web/src/core/session/session.ts
expect 'shared code' 'backend bff app shared' shared/src/commonMain/kotlin/Money.kt
expect 'API contract' 'bff app api-contract storefront web' api-contract/openapi.yaml
expect 'domain examples' 'backend bff app shared api-contract storefront web' domain-examples/order-total.json
expect 'design tokens' 'bff app design storefront web' design/menulabs.tokens.json
expect 'fonts of the app' 'app design' app/dashboard/src/commonMain/composeResources/font/figtree.ttf
expect 'storefront script' 'bff storefront' storefront/src/cart.ts
expect 'rules in TypeScript' 'bff storefront' rules-ts/product-price.ts
expect 'overlapping areas' 'backend bff app shared' shared/a.kt bff/b.kt
expect 'local environment' 'backend local-environment' compose.yaml
expect 'container build context' 'local-environment' .dockerignore
for file in build-logic/settings.gradle.kts gradle/libs.versions.toml gradle.properties settings.gradle.kts build.gradle.kts gradlew gradlew.bat; do
  expect "common Gradle build: $file" 'build-logic backend bff app shared' "$file"
done
expect 'CI definition' "$everything" .github/workflows/ci.yml
expect 'unknown file' "$everything" new-area/file.txt
expect 'unknown file among documents' "$everything" README.md Dockerfile
expect 'path with spaces' 'backend' 'backend/a file.txt'
expect 'similar name is not the area' "$everything" backend-old/file.txt

actual=$("$script" --all | tr '\n' ' ' | sed 's/ *$//')
if [ "$actual" = "$everything" ]; then
  echo 'ok   main branch'
else
  echo "FAIL main branch: got [$actual]"
  failures=$((failures + 1))
fi

[ "$failures" -eq 0 ]
