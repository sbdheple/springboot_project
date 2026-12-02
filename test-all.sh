#!/usr/bin/env bash
set -euo pipefail

root_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
(
  cd "$root_dir/backend"
  ./mvnw clean test
)

printf '\nJUnit tests passed. JaCoCo report: %s/backend/target/site/jacoco/index.html\n' "$root_dir"
