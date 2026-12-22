#!/bin/sh
# Ejecuta las colecciones de Postman y los archivos .http en un entorno aislado.
# Uso: pruebas-api/ejecutar.sh [postman|http|todo]   (ver docs/pruebas-api.md)
set -u

MODO=${1:-todo}
case "$MODO" in
    postman | http | todo) ;;
    *) echo "Uso: $0 [postman|http|todo]" >&2; exit 2 ;;
esac

cd "$(dirname "$0")/.." || exit 2
[ -f .env ] || { echo "Falta .env: copie .env.example y complete CLIENT_ID y CLIENT_SECRET." >&2; exit 2; }

PROYECTO=elections-gt-pruebas
REPORTES=target/pruebas-api
PAUSA_MS=${PAUSA_MS:-400}
UID_PRUEBAS=$(id -u)
GID_PRUEBAS=$(id -g)
export UID_PRUEBAS GID_PRUEBAS
# Con APP_IMAGE se prueba una imagen ya publicada, sin construirla.
[ -z "${APP_IMAGE:-}" ] || export IMAGEN_PRUEBAS="$APP_IMAGE"

DEMO=
FALLOS=

compose() {
    if [ -n "$DEMO" ]; then
        docker compose -p "$PROYECTO" -f docker-compose.yml -f docker-compose.demo.yml \
            -f docker-compose.pruebas.yml "$@"
    else
        docker compose -p "$PROYECTO" -f docker-compose.yml -f docker-compose.pruebas.yml "$@"
    fi
}

borrar() {
    compose --profile ejecutores down -v --remove-orphans >/dev/null 2>&1
}

# $1: "limpia" o "demo". Siempre empieza con una base nueva.
levantar() {
    borrar
    DEMO=
    [ "$1" = limpia ] || DEMO=1
    echo "==> Base $1"
    if compose up -d --no-build --wait >"$REPORTES/arranque.log" 2>&1; then
        return
    fi
    tail -n 20 "$REPORTES/arranque.log" >&2
    compose logs --tail 40 app >&2
    exit 1
}

# $1: nombre del reporte; $2: colección; el resto son opciones de Newman.
coleccion() {
    nombre=$1
    archivo=$2
    shift 2
    compose run --rm -T newman run "postman/$archivo.postman_collection.json" \
        --env-var baseUrl=http://app:8080 --working-dir /proyecto \
        --delay-request "$PAUSA_MS" --timeout-request 20000 \
        --reporters cli,junit --reporter-junit-export "/reportes/postman-$nombre.xml" \
        --reporter-cli-no-banner "$@" || FALLOS="$FALLOS postman-$nombre"
}

# $1: carpeta de http/ y nombre del reporte; $2: ambiente. Ejecuta todos sus archivos, en orden
# y con las variables globales compartidas.
peticiones() {
    carpeta=$1
    ambiente=$2
    mkdir -p "$REPORTES/http-$carpeta"
    archivos=$(cd "http/$carpeta" && ls ./*.http | sed "s|^\./|$carpeta/|")
    # shellcheck disable=SC2086 # los nombres no tienen espacios
    compose run --rm -T ijhttp --no-progress --socket-timeout 20000 \
        --env-file /pruebas/http-client.env.json --env "$ambiente" \
        --report="/reportes/http-$carpeta" $archivos || FALLOS="$FALLOS http-$carpeta"
}

con_postman() {
    levantar limpia
    coleccion 01-general ElectionsGT --folder "01 Registro" --folder "02 Login" \
        --folder "03 Territorios" --folder "05 Reloj de pruebas" \
        --folder "06 Elecciones, centros y mesas"
    coleccion 07-partidos ElectionsGT-07-partidos-candidaturas
    compose stop mailpit >/dev/null 2>&1
    coleccion 11-correo-detenido ElectionsGT-11-fallo-correo --folder "01 Correo detenido"
    compose up -d --no-build --wait mailpit >/dev/null 2>&1
    coleccion 11-correo-restablecido ElectionsGT-11-fallo-correo --folder "02 Correo restablecido"
    coleccion 08-empadronamiento ElectionsGT-08-empadronamiento
    coleccion 09-notificaciones ElectionsGT-09-notificaciones
    coleccion 12-ciclo-completo ElectionsGT-12-ciclo-completo

    levantar demo
    coleccion 04-archivos ElectionsGT --folder "04 Archivos"
    coleccion 10-votacion ElectionsGT-10-votacion
}

con_http() {
    levantar limpia
    peticiones produccion pruebas

    levantar demo
    peticiones demo demo
}

rm -rf "$REPORTES"
mkdir -p "$REPORTES/http"
# IntelliJ guarda las descargas con ">>!"; el CLI no puede con respuestas binarias.
cp -r http/produccion http/demo "$REPORTES/http/"
sed -i '/^>>!/d' "$REPORTES"/http/*/*.http
trap 'borrar' EXIT
trap 'exit 130' INT TERM

if [ -z "${APP_IMAGE:-}" ]; then
    echo "==> Construyendo la imagen"
    compose build app >"$REPORTES/construccion.log" 2>&1 || {
        tail -n 30 "$REPORTES/construccion.log" >&2
        exit 1
    }
fi

[ "$MODO" = http ] || con_postman
[ "$MODO" = postman ] || con_http

echo
echo "Reportes en $REPORTES"
if [ -n "$FALLOS" ]; then
    echo "Con fallos:$FALLOS" >&2
    exit 1
fi
echo "Todas las pruebas pasaron."
