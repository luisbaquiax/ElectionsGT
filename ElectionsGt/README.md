# ElectionsGT

Backend de un proceso electoral simulado: monolito modular con Java 25, Spring Boot y PostgreSQL.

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

Importe `postman/ElectionsGT.postman_collection.json` en Postman y ejecútela en orden.
La carpeta `04 Archivos` requiere los datos de demostración. La `06 Elecciones, centros y mesas`
se ejecuta sin ellos, porque ya traen una elección abierta y solo puede haber una sin publicar.

`postman/ElectionsGT-07-partidos-candidaturas.postman_collection.json` es una colección aparte que
recorre partidos y candidaturas. Úsela sin los datos de demostración y con una base nueva:

1. Defina `ADMIN_*` y `REVISOR1_*` en `.env` y copie usuarios y claves a las variables de la
   colección.
2. Si Postman no encuentra los archivos, selecciónelos de `demo/minio/archivos` o ponga esta
   carpeta como directorio de trabajo.
3. Ejecute las peticiones en orden.

`postman/ElectionsGT-08-empadronamiento.postman_collection.json` continúa en la misma base, después
de la 07. Completa los requisitos, programa la elección y recorre el empadronamiento, el padrón y la
ocupación. Requiere `RELOJ_CONFIGURABLE=true` y se ejecuta una vez por base.

`postman/ElectionsGT-09-notificaciones.postman_collection.json` muestra las notificaciones que generan
la 07 y la 08, y permite reintentar una fallida.

`postman/ElectionsGT-10-votacion.postman_collection.json` vota, cierra la elección y publica los
resultados en JSON y PDF. Al contrario que las anteriores, usa los datos de demostración. Requiere
`RELOJ_CONFIGURABLE=true` y se ejecuta una vez por base.

## Correo

Las revisiones y los empadronamientos envían un correo a la cuenta del ciudadano. En `.env`, defina
`MAIL_*` como en `.env.example`; en Gmail, `MAIL_PASSWORD` es una contraseña de aplicación y
`MAIL_SMTP_STARTTLS=true` es obligatorio.

Antes de ejecutar las colecciones, cambie `correo` (07) y `correoVotante` (08) por direcciones propias:
las de `example.com` rebotan. En Gmail sirven alias como `cuenta+votante@gmail.com`. No suba a Git
la colección con sus direcciones.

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
