#!/usr/bin/env bash
# Construye la imagen de una versión y la publica en Docker Hub.
#
#   ./scripts/publicar-imagen.sh 1.1.0
#
# Requisitos: haber iniciado sesión con "docker login" y que exista la etiqueta de Git v<versión>
# en el commit actual. DOCKERHUB_USUARIO cambia el repositorio (por defecto, luisbaquiax).
set -euo pipefail

VERSION="${1:-}"
USUARIO="${DOCKERHUB_USUARIO:-luisbaquiax}"
IMAGEN="$USUARIO/elections-gt"

if [[ ! "$VERSION" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
    echo "Uso: $0 <versión>, por ejemplo $0 1.1.0" >&2
    exit 1
fi

cd "$(dirname "$0")/.."

# La imagen debe corresponder a un commit: nada pendiente en lo que entra a la imagen.
if [[ -n "$(git status --porcelain -- src pom.xml Dockerfile .mvn mvnw)" ]]; then
    echo "Hay cambios sin commit en src, pom.xml o Dockerfile. Haga commit antes de publicar." >&2
    exit 1
fi

if [[ "$(git rev-parse -q --verify "refs/tags/v$VERSION^{commit}" || true)" != "$(git rev-parse HEAD)" ]]; then
    echo "La etiqueta v$VERSION no existe o no apunta al commit actual." >&2
    echo "Créela con: git tag v$VERSION && git push origin v$VERSION" >&2
    exit 1
fi

# Una versión publicada no se reemplaza: si hay un error, se publica la siguiente.
if docker manifest inspect "$IMAGEN:$VERSION" > /dev/null 2>&1; then
    echo "$IMAGEN:$VERSION ya existe en Docker Hub. Publique una versión nueva." >&2
    exit 1
fi

docker build \
    -t "$IMAGEN:$VERSION" \
    -t "$IMAGEN:latest" \
    --label org.opencontainers.image.version="$VERSION" \
    --label org.opencontainers.image.revision="$(git rev-parse --short HEAD)" \
    .

docker push "$IMAGEN:$VERSION"
docker push "$IMAGEN:latest"

echo "Publicada $IMAGEN:$VERSION ($(docker image inspect "$IMAGEN:$VERSION" --format '{{index .RepoDigests 0}}'))"
