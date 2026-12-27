#!/usr/bin/env bash
# The clients to publish: those with no version tag yet, or whose spec file or code differs from their
# newest one (docs/modules/platform/web/openapi.md, Publishing).
# Run from the repo's root, with the tags fetched. Prints "clients=<the client directories>".
set -euo pipefail

spec_of() {
  case $1 in
    api-client) echo openapi.json ;;
    admin-client) echo openapi-admin.json ;;
  esac
}
shared=(
  clients/mutator/src clients/mutator/package.json
  clients/scripts clients/orval.config.ts clients/tsdown.config.ts
  clients/package.json clients/pnpm-lock.yaml clients/pnpm-workspace.yaml clients/tsconfig.json
)

publish=()
for client in api-client admin-client; do
  newest=$(git tag --list "$client-v*" | sort -V | tail -n 1)
  if [[ -z $newest ]] ||
    [[ -n $(git diff --name-only "$newest" HEAD -- "$(spec_of "$client")" "clients/$client/src" "clients/$client/package.json" "${shared[@]}") ]]; then
    publish+=("$client")
  fi
done

printf 'clients=%s\n' "${publish[*]-}"
