#!/usr/bin/env bash
# Publishes a built client at its next version, one more than its highest on GitHub Packages or 0.0.1
# when it has none, then tags the commit <client>-v<version>.
# Usage: publish-client.sh <client directory>
# Run from the repo's root, with GITHUB_REPOSITORY set, npm signed in to GitHub Packages and gh to GitHub.
set -euo pipefail

client=${1:?client directory}
sha=$(git rev-parse HEAD)
cd "clients/$client"

package=$(jq -r .name package.json)
if ! versions=$(npm view "$package" versions --json); then
  if [[ $(jq -r '.error.code' <<<"$versions") != E404 ]]; then
    echo "could not read the versions of $package: $versions" >&2
    exit 1
  fi
  versions='[]'
fi
# npm prints a single version as a string, not a list.
highest=$(jq '[.] | flatten | map(ltrimstr("0.0.") | tonumber) | max // 0' <<<"$versions")
version=0.0.$((highest + 1))

npm pkg set version="$version"
pnpm publish --no-git-checks
gh api "repos/$GITHUB_REPOSITORY/git/refs" -f "ref=refs/tags/$client-v$version" -f "sha=$sha" --silent
echo "::notice::Published $package $version from ${sha:0:7}"
