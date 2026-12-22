#!/usr/bin/env bash
# Descarga una versión publicada en Docker Hub y levanta el sistema con ella, sin construir nada.
#
#   ./scripts/arrancar-desde-docker-hub.sh 1.0.0          # base sin datos ficticios
#   ./scripts/arrancar-desde-docker-hub.sh 1.0.0 demo     # con los datos de demostración
#
# Usa el .env del proyecto. Detiene la aplicación que esté levantada, pero conserva sus volúmenes.
set -euo pipefail

VERSION="${1:-}"
MODO="${2:-base}"
USUARIO="${DOCKERHUB_USUARIO:-luisbaquiax}"
export APP_IMAGE="$USUARIO/elections-gt:$VERSION"

if [[ -z "$VERSION" || ! "$MODO" =~ ^(base|demo)$ ]]; then
    echo "Uso: $0 <versión> [base|demo]" >&2
    exit 1
fi

cd "$(dirname "$0")/.."

ARCHIVOS=(-f docker-compose.yml)
[[ "$MODO" == demo ]] && ARCHIVOS+=(-f docker-compose.demo.yml)

docker compose "${ARCHIVOS[@]}" down

# Sin copia local, Compose solo puede obtener la imagen de Docker Hub.
docker image rm "$APP_IMAGE" > /dev/null 2>&1 || true
docker compose "${ARCHIVOS[@]}" pull app
docker compose "${ARCHIVOS[@]}" up -d --no-build --wait

PUERTO="$(docker compose "${ARCHIVOS[@]}" port app 8080 | cut -d: -f2)"
echo
docker compose "${ARCHIVOS[@]}" images app
echo "Digest:  $(docker image inspect "$APP_IMAGE" --format '{{index .RepoDigests 0}}')"
echo "Versión: $(docker image inspect "$APP_IMAGE" --format '{{index .Config.Labels "org.opencontainers.image.version"}} (commit {{index .Config.Labels "org.opencontainers.image.revision"}})')"
echo "Salud:   $(curl -s "http://localhost:$PUERTO/actuator/health")"
