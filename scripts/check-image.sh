#!/usr/bin/env bash
# Starts a built canja-api image against a fresh Postgres and waits for it to be ready.
# Usage: check-image.sh <image> <architecture>
# Fails if the image isn't for that architecture, or isn't ready within 5 minutes; then prints both
# containers' logs. The settings are placeholders: nothing reaches mail or files at startup.
set -euo pipefail

(( $# == 2 )) || { echo "usage: check-image.sh <image> <architecture>" >&2; exit 1; }
image=$1
architecture=$2
roles="$(cd "$(dirname "$0")/.." && pwd)/src/test/resources/database/roles.sql"

actual=$(docker image inspect "$image" --format '{{.Architecture}}')
[[ $actual == "$architecture" ]] || { echo "$image is $actual, not $architecture" >&2; exit 1; }

cleanup() {
  docker rm -f canja-check-api canja-check-postgres > /dev/null 2>&1 || true
  docker network rm canja-check > /dev/null 2>&1 || true
}
trap cleanup EXIT

docker network create canja-check > /dev/null
docker run -d --name canja-check-postgres --network canja-check \
  -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=canja \
  -v "$roles:/docker-entrypoint-initdb.d/roles.sql:ro" \
  postgres:18-alpine > /dev/null
docker run -d --name canja-check-api --network canja-check --platform "linux/$architecture" -p 8081:8081 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://canja-check-postgres:5432/canja \
  -e SPRING_DATASOURCE_USERNAME=canja_app -e SPRING_DATASOURCE_PASSWORD=canja_app \
  -e SPRING_FLYWAY_USER=canja_owner -e SPRING_FLYWAY_PASSWORD=canja_owner \
  -e CANJA_ADMIN_APIKEYHASH=0000000000000000000000000000000000000000000000000000000000000000 \
  -e CANJA_EMAIL_SENDER=smtp -e "CANJA_EMAIL_FROM=Canja <no-reply@canja.test>" \
  -e SPRING_MAIL_HOST=localhost -e SPRING_MAIL_PORT=1025 \
  -e CANJA_WEB_SIGNINURL=http://localhost/sign-in -e CANJA_WEB_ALLOWEDORIGIN=http://localhost \
  -e CANJA_OAUTH_ISSUER=http://localhost:8080 -e CANJA_OAUTH_CONNECTURL=http://localhost/connect \
  -e CANJA_FILES_BUCKET=canja-files -e CANJA_FILES_ENDPOINT=http://localhost:9000 \
  -e CANJA_FILES_ACCESSKEYID=check -e CANJA_FILES_SECRETACCESSKEY=check \
  -e CANJA_FILES_PUBLICBASEURL=http://localhost:9000/canja-files \
  "$image" > /dev/null

for _ in $(seq 150); do
  if curl -sf http://localhost:8081/actuator/health/readiness | grep -q '"UP"'; then
    echo "$image ($architecture) is ready"
    exit 0
  fi
  sleep 2
done

echo "$image ($architecture) wasn't ready within 5 minutes" >&2
docker logs canja-check-postgres
docker logs canja-check-api
exit 1
