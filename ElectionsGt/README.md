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
La carpeta `04 Archivos` requiere los datos de demostración.

## Pruebas

`./mvnw verify` ejecuta las unitarias y las de integración; estas últimas requieren Docker.
