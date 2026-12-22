# ElectionsGT

Backend de un proceso electoral simulado: monolito modular con Java 25, Spring Boot y PostgreSQL.

La arquitectura, los diagramas y las decisiones de diseño están en el
[manual técnico](MANUAL_TECNICO.md); la evidencia de funcionamiento, en
[docs/evidencias](docs/evidencias/README.md).

## Arranque con Docker Compose

Copie `.env.example` como `.env` y complete las credenciales de PostgreSQL, JWT, RENAP y correo.

### Con datos de demostración

```sh
docker compose -f docker-compose.yml -f docker-compose.demo.yml up -d --build --wait
```

La primera vez, Flyway carga los datos ficticios de `demo/sql`. Para volver al estado inicial,
borre los volúmenes de la demostración y repita el comando anterior:

```sh
docker compose -f docker-compose.yml -f docker-compose.demo.yml down -v
```

### Sin datos ficticios

```sh
docker compose up -d --build --wait
```

Solo crea las tablas y las cuentas `ADMIN_*` y `REVISOR*_*` definidas en `.env`. Los datos de
demostración no forman parte del `.jar` ni de la imagen, y usan volúmenes distintos.

La aplicación queda en `http://localhost:8080` (variable `SERVER_PORT`). Con
`SWAGGER_HABILITADO=true`, Swagger UI está en `/swagger-ui.html`.

## Imagen en Docker Hub

La imagen está publicada en
[`luisbaquiax/elections-gt`](https://hub.docker.com/r/luisbaquiax/elections-gt), con una etiqueta
por versión (`1.0.0`) y `latest`. No contiene secretos: las credenciales se inyectan al arrancar,
desde `.env`.

### Arrancar desde Docker Hub

```sh
./scripts/arrancar-desde-docker-hub.sh 1.0.0          # base sin datos ficticios
./scripts/arrancar-desde-docker-hub.sh 1.0.0 demo     # con los datos de demostración
```

El script detiene la aplicación levantada, sin borrar sus volúmenes. Luego borra la copia local de
la imagen, la descarga de Docker Hub y levanta todo con `--no-build`. Al final muestra la imagen,
su digest, el commit del que proviene y el estado de salud.

Equivale a lo siguiente, ejecutado desde esta carpeta:

```sh
export APP_IMAGE=luisbaquiax/elections-gt:1.0.0
docker compose pull app
docker compose up -d --no-build --wait
```

Sin Compose, la imagen necesita PostgreSQL y MinIO accesibles y las variables de `.env`:
`docker run --env-file .env -p 8080:8080 luisbaquiax/elections-gt:1.0.0`.

### Publicar una versión nueva

Se sigue versionado semántico: cambios incompatibles en la API suben el primer número, funciones
nuevas el segundo y correcciones el tercero. Una versión publicada no se reemplaza: si tiene un
error, se publica la siguiente.

```sh
git tag v1.1.0 && git push origin v1.1.0
docker login -u luisbaquiax                 # con un Access Token de Docker Hub
./scripts/publicar-imagen.sh 1.1.0
```

El script se niega a publicar si hay cambios sin commit en el código, si la etiqueta `v<versión>`
no apunta al commit actual o si la versión ya existe en Docker Hub. Construye la imagen con su
versión y commit como etiquetas OCI y publica `<versión>` y `latest`.

La evidencia de la publicación está en [docs/dockerhub](docs/dockerhub/evidencia-docker-hub.png).

Evidencia de la construccion de la imagen [docs/dockerhub](docs/dockerhub/evidencia-construccion-imagen-docker-hub.png).

## Datos de demostración

| Cuenta | Usuario | Contraseña |
|---|---|---|
| Administrador | `admin` | `admin-demo-2027` |
| Revisores | `revisor1`, `revisor2` | `revisor-demo-2027` |
| 50 ciudadanos | su CUI, por ejemplo `2884964280101` | `ciudadano-demo-2027` |

- El ciudadano `2884964280101` representa al partido ALCI y ya votó.
- `3615917650103`, `3000377970104` y `3769802570107` están empadronados y aún no votan.
- `0010043860905` existe en RENAP y no tiene cuenta: sirve para mostrar el registro.

La elección `EG-2027` queda abierta durante `DEMO_DURACION_JORNADA` (12 horas). Con
`10 minutes` se puede mostrar el cierre de la jornada.

## Archivos

Los archivos se guardan en MinIO, en el bucket privado `elections-gt`; su consola está en
`http://localhost:9001`. La base conserva solo sus metadatos. Las imágenes públicas se descargan
en `GET /api/archivos/{id}`; con la demostración, el logotipo de ALCI es `/api/archivos/1`.

Compose configura la conexión. Para ejecutar la aplicación fuera de Compose, defina en `.env`
`MINIO_ROOT_USER`, `MINIO_ROOT_PASSWORD` y, si no es `http://localhost:9000`, `MINIO_URL`.

## Peticiones

Los flujos se recorren con archivos `.http` del **cliente HTTP de IntelliJ IDEA**, en `http/`. Cada
petición comprueba el estado HTTP y, en los casos negativos, el código de error. También hay
colecciones de Postman equivalentes en `postman/`.

Las variables están en `http/http-client.env.json`, sin secretos. Las claves locales del ambiente
`dev` van en `http/http-client.private.env.json`, que Git ignora: créelo a partir de
`http/http-client.private.env.example.json`, con `claveAdmin` y `claveRevisor` iguales a
`ADMIN_PASSWORD` y `REVISOR1_PASSWORD` de `.env`. En ambas bases hace falta
`RELOJ_CONFIGURABLE=true`. Las descargas (logotipos, documentos y PDF de resultados) se guardan en
`http/descargas/`.

### Por qué hay dos carpetas

Los flujos se prueban en dos bases distintas porque necesitan datos diferentes:

- **`produccion`** parte de una base vacía y crea por HTTP lo mínimo para recorrer cada flujo:
  una elección, un centro, un partido y un votante. Así se ve cada paso con sus validaciones.
- **`demo`** necesita volumen: decenas de ciudadanos, centros y votos para mostrar la votación por
  lotes, la participación y los resultados. Crearlo por HTTP llevaría minutos y agotaría la cuota de
  RENAP (60 consultas por minuto), así que se carga con SQL.

No pueden compartir base: la demostración ya trae una elección abierta, y solo puede existir una
elección sin publicar a la vez. Cada una usa sus propios volúmenes.

### Producción: `http/produccion`, ambiente `dev`

**Qué carga:** solo las tablas y las cuentas `ADMIN_*` y `REVISOR*_*` de `.env`.

```sh
docker compose up -d --build --wait
```

Ejecute los archivos en este orden. Cada uno usa los datos y tokens que dejan los anteriores.

| # | Archivo | Flujo | Casos negativos |
|---|---|---|---|
| 1 | `01-acceso` | Registro con RENAP y login | CUI repetido 409, datos inválidos 400, inhabilitado o inexistente 422, RENAP caído 503 o lento 504, credenciales 401, sin token 401 |
| 2 | `02-territorios` | Departamentos y municipios | Código mal formado 400, inexistente 404 |
| 3 | `03-reloj` | Login del administrador y reloj simulado | |
| 4 | `04-elecciones` | Elección, calendario, centros y mesas | Programar antes de tiempo 409, segunda elección 409, capacidad no positiva 400 |
| 5 | `05-partidos-candidaturas` | Inscripción, observación, corrección, aprobación y rechazo de partidos y candidaturas; descarga de archivos | Aprobar dos veces 409, sin token 401, alcaldía sin municipio 400, archivo inexistente 404, rechazar sin motivo 400, aprobar una candidatura rechazada 409, corregir un partido rechazado 409 |
| 6 | `06-empadronamiento` | Programación, empadronamiento, padrón y ocupación | Empadronarse dos veces 409, padrón como ciudadano 403, municipio sin centros 422 |
| 7 | `07-notificaciones` | Notificaciones enviadas | Sin token 401 |
| 8 | `08-ciclo-completo` | Apertura, voto, cierre, escrutinio y publicación | Abrir o votar antes de tiempo 409, sin empadronar 403, votar dos veces 409 |
| 9 | `09-consultar-resultados` | Participación y resultados en JSON y PDF, sin login | Nivel inválido 400 |

Del 1 al 8 se ejecutan una vez por base; el 9 se puede repetir. Para empezar de nuevo,
`docker compose down -v` borra esta base y sus archivos.

### Demostración: `http/demo`, ambiente `demo`

**Qué carga** `demo/sql/V1000__demo_data.sql`, con datos ficticios:

| Dato | Cantidad |
|---|---|
| Elección `EG-2027` | Abierta durante `DEMO_DURACION_JORNADA` (12 horas) |
| Centros y mesas | 36 centros y 49 mesas, en 36 municipios de Guatemala y Quetzaltenango |
| Partidos | 6: 3 aprobados, 1 pendiente, 1 observado y 1 rechazado |
| Candidaturas | 78: 3 presidenciales y 72 alcaldías aprobadas, más 3 sin aprobar |
| Ciudadanos | 50 cuentas, todas empadronadas |
| Votos | 30 papeletas; quedan 20 ciudadanos por votar |

`minio-init` sube a MinIO el logotipo, la fotografía y el documento que usan esos registros. Las
cuentas están en [Datos de demostración](#datos-de-demostración).

```sh
docker compose down    # si la aplicación sin demostración está levantada; conserva su base
docker compose -f docker-compose.yml -f docker-compose.demo.yml up -d --build --wait
```

| # | Archivo | Flujo | Casos negativos |
|---|---|---|---|
| 1 | `01-archivos` | Logotipo público de un partido aprobado | Documento privado 404, inexistente 404, id inválido 400 |
| 2 | `02-votacion` | Voto, cierre, verificación y publicación de resultados | Papeleta incompleta 400, votar dos veces 409 |
| 3 | `03-consultar-resultados` | Participación y resultados con volumen, en JSON y PDF | Nivel inválido 400 |

El 2 se ejecuta una vez por base, porque cierra la elección; el 3 se puede repetir. Para volver al
estado inicial, `docker compose -f docker-compose.yml -f docker-compose.demo.yml down -v` borra la
base y los archivos de la demostración, no los de producción.

### Ejecución automática: `pruebas-api/ejecutar.sh`

Ejecuta todo lo anterior sin IntelliJ ni Postman. Solo requiere Docker y las credenciales de RENAP
en `.env`.

```sh
./pruebas-api/ejecutar.sh           # .http y Postman
./pruebas-api/ejecutar.sh http      # solo los .http
./pruebas-api/ejecutar.sh postman   # solo Postman
```

1. Construye la imagen de la aplicación. Con `APP_IMAGE=usuario/elections-gt:etiqueta`, prueba esa
   imagen sin construirla.
2. Levanta un entorno aislado, `elections-gt-pruebas`, con volúmenes propios, sin publicar puertos y
   con cuentas ficticias. No toca la aplicación ni la demostración que tenga levantadas. El correo
   lo recibe Mailpit; RENAP es el real.
3. Sobre una base vacía ejecuta `http/produccion` en orden. Luego la borra, levanta otra con los
   datos de demostración y ejecuta `http/demo`. Con Postman sigue el mismo esquema y, además,
   detiene el correo para probar notificaciones fallidas y su reintento.
4. Guarda los reportes JUnit en `target/pruebas-api` y borra el entorno al terminar, aunque falle.

Termina con código 0 si todo pasa y con 1 si algo falla. No guarda las descargas: su cliente no
admite respuestas binarias. El detalle está en [docs/pruebas-api.md](docs/pruebas-api.md).

## Correo

Se envía un correo a la cuenta del ciudadano al registrarse, inscribir o corregir un partido o una
candidatura, recibir una revisión y empadronarse. En `.env`, defina
`MAIL_*` como en `.env.example`; en Gmail, `MAIL_PASSWORD` es una contraseña de aplicación y
`MAIL_SMTP_STARTTLS=true` es obligatorio.

Las pruebas automáticas no usan este correo. Antes de ejecutar las colecciones a mano, cambie `correo`
(07), `correoRepresentante` (11) y `correoVotante` (08) por direcciones propias: las de `example.com`
rebotan. En Gmail sirven alias como `cuenta+votante@gmail.com`. No suba a Git la colección con sus
direcciones.

Para mostrar un fallo controlado, arranque con `MAIL_PORT=1` y haga un trámite: se confirma y su
notificación queda `FALLIDA`. Restaure el puerto, reinicie y reinténtela con la colección 09.

## Simular la fecha en Postman

Solo para pruebas: permite recorrer una elección completa sin esperar las fechas reales. El
reloj es del servidor, así que se ajusta una vez y afecta a todas las peticiones siguientes.

1. En `.env`, defina `RELOJ_CONFIGURABLE=true` y vuelva a levantar la aplicación.
2. En las variables de la colección, revise `admin` y `claveAdmin`. Traen la cuenta de
   demostración; sin esos datos, use `ADMIN_USERNAME` y `ADMIN_PASSWORD`.
3. En la carpeta `05 Reloj de pruebas`, envíe `01 Login del administrador`.
4. Escriba la fecha en la variable `fechaSimulada`, por ejemplo `2027-06-27T07:00:00`, y envíe
   `02 Simular fecha`. Es hora de Guatemala, sin `Z` ni desfase.
5. Pruebe la operación. Repita el paso 4 para avanzar a otra fase.
6. Al terminar, envíe `05 Volver a la hora real`.

| Petición | Uso |
|---|---|
| `GET /api/clock` | Hora de la aplicación, hora real y si está simulada |
| `PUT /api/clock` con `{"dateTime": "2027-06-27T07:00:00"}` | Simular una fecha |
| `POST /api/clock/reset` | Volver a la hora real |

- Solo lo usa el administrador. Con `RELOJ_CONFIGURABLE=false`, el valor por defecto, la ruta
  responde 404 y se usa la hora real.
- El tiempo sigue corriendo desde la fecha simulada. Al reiniciar vuelve a la hora real.
- Cambiar la hora no cambia el estado de la elección ni borra datos: las transiciones las
  sigue ejecutando el administrador.
- Los tokens siempre vencen según la hora real.

## Pruebas

`./mvnw verify` ejecuta las unitarias y las de integración; estas últimas requieren Docker.
