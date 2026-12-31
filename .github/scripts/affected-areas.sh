#!/bin/sh
set -eu

all='build-logic backend bff app shared api-contract design storefront web local-environment'
affected=' '

add() {
  for area in "$@"; do
    affected="$affected$area "
  done
}

affected_by() {
  case $1 in
    build-logic/* | gradle/* | gradle.properties | gradlew | gradlew.bat | build.gradle.kts | settings.gradle.kts)
      add build-logic backend bff app shared ;;
    backend/*) add backend ;;
    bff/*) add bff ;;
    app/dashboard/src/commonMain/composeResources/font/*) add app design ;;
    app/*) add app ;;
    shared/*) add shared backend bff app ;;
    api-contract/*) add api-contract bff app storefront web ;;
    domain-examples/*) add shared backend bff app api-contract storefront web ;;
    design/*) add design bff app storefront web ;;
    storefront/* | rules-ts/*) add storefront bff ;;
    web/src/core/session/* | web/src/core/api/* | web/local-environment.test.mjs) add web local-environment ;;
    web/*) add web ;;
    compose.yaml) add local-environment backend ;;
    .dockerignore) add local-environment ;;
    docs/* | openspec/* | .agents/* | .claude/* | .githooks/* | LICENSES/*) ;;
    .gitleaks.toml | LICENSE) ;;
    */*) add "$all" ;;
    *.md) ;;
    *) add "$all" ;;
  esac
}

if [ "${1:-}" = --all ]; then
  add "$all"
else
  while IFS= read -r file; do
    affected_by "$file"
  done
fi

for area in $all; do
  case $affected in
    *" $area "*) echo "$area" ;;
  esac
done
