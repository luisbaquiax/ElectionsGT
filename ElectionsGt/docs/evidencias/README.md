# Evidencia de funcionamiento

Este documento reúne la evidencia de funcionamiento que pide el enunciado:

1. La colección de peticiones ejecutable, organizada por flujo y con casos negativos.
2. La evidencia de las integraciones con correo y almacenamiento, y el registro de
   notificaciones.

## 1. Colección de peticiones

| Herramienta | Ubicación | Variables |
|---|---|---|
| **Cliente HTTP de IntelliJ IDEA** (herramienta principal) | [`http/produccion`](../../http/produccion) y [`http/demo`](../../http/demo) | [`http/http-client.env.json`](../../http/http-client.env.json), ambientes `dev` y `demo` |
| Postman, colecciones equivalentes | [`postman/`](../../postman) | Variables de cada colección |
| Ejecución automática, sin IntelliJ ni Postman | [`pruebas-api/ejecutar.sh`](../../pruebas-api/ejecutar.sh) | Entorno aislado de [`docker-compose.pruebas.yml`](../../docker-compose.pruebas.yml) |

**Variables sin secretos.** `http-client.env.json` solo trae URL, CUI de prueba, usuarios y el
código de la elección. Las contraseñas de `dev` van en `http/http-client.private.env.json`, que
Git ignora; se crea a partir de
[`http-client.private.env.example.json`](../../http/http-client.private.env.example.json). El
ambiente `demo` usa las contraseñas ficticias de la demostración, que el enunciado permite
versionar. Las credenciales de RENAP, SMTP y MinIO nunca aparecen en las peticiones.

**Comprobaciones.** Cada petición verifica el estado HTTP y, en los casos negativos, el código de
error del Problem Details.

### Orden de ejecución: `http/produccion`, ambiente `dev`

Parte de una base vacía, levantada con `docker compose up -d --build --wait` y con
`RELOJ_CONFIGURABLE=true`. Cada archivo usa los datos y tokens que dejan los anteriores.

| # | Archivo | Flujo | Casos negativos |
|---|---|---|---|
| 1 | [`01-acceso.http`](../../http/produccion/01-acceso.http) | Registro con RENAP y login | CUI repetido 409, datos inválidos 400, inhabilitado o inexistente 422, RENAP caído 503 o lento 504, credenciales 401, sin token 401 |
| 2 | [`02-territorios.http`](../../http/produccion/02-territorios.http) | Departamentos y municipios | Código mal formado 400, inexistente 404 |
| 3 | [`03-reloj.http`](../../http/produccion/03-reloj.http) | Login del administrador y reloj simulado | — |
| 4 | [`04-elecciones.http`](../../http/produccion/04-elecciones.http) | Elección, calendario, centros y mesas | Programar antes de tiempo 409, segunda elección 409 |
| 5 | [`05-partidos-candidaturas.http`](../../http/produccion/05-partidos-candidaturas.http) | Inscripción, observación, corrección, aprobación y descarga de archivos | Aprobar dos veces 409, sin token 401, alcaldía sin municipio 400, archivo inexistente 404 |
| 6 | [`06-empadronamiento.http`](../../http/produccion/06-empadronamiento.http) | Programación, empadronamiento, padrón y ocupación | Empadronarse dos veces 409, padrón como ciudadano 403, municipio sin centros 422 |
| 7 | [`07-notificaciones.http`](../../http/produccion/07-notificaciones.http) | Registro de notificaciones | Sin token 401 |
| 8 | [`08-ciclo-completo.http`](../../http/produccion/08-ciclo-completo.http) | Apertura, voto, cierre, escrutinio y publicación | Abrir o votar antes de tiempo 409, sin empadronar 403, votar dos veces 409 |
| 9 | [`09-consultar-resultados.http`](../../http/produccion/09-consultar-resultados.http) | Participación y resultados en JSON y PDF, sin login | Nivel inválido 400 |

### Orden de ejecución: `http/demo`, ambiente `demo`

Usa la base con datos de demostración:
`docker compose -f docker-compose.yml -f docker-compose.demo.yml up -d --build --wait`.

| # | Archivo | Flujo | Casos negativos |
|---|---|---|---|
| 1 | [`01-archivos.http`](../../http/demo/01-archivos.http) | Logotipo público de un partido aprobado | Documento privado 404, inexistente 404, id inválido 400 |
| 2 | [`02-votacion.http`](../../http/demo/02-votacion.http) | Voto, cierre, verificación y publicación de resultados | Papeleta incompleta 400, votar dos veces 409 |
| 3 | [`03-consultar-resultados.http`](../../http/demo/03-consultar-resultados.http) | Participación y resultados con volumen, en JSON y PDF | Nivel inválido 400 |

### Colecciones de Postman

| Base | Colección | Flujo |
|---|---|---|
| Vacía | `ElectionsGT`, sin la carpeta `04 Archivos` | Registro, login, territorios, reloj, elección, centros y mesas |
| Vacía | `ElectionsGT-07-partidos-candidaturas` | Inscripción, observación, corrección y aprobación (37 peticiones) |
| Vacía | `ElectionsGT-11-fallo-correo` | Correo caído, notificación `FALLIDA` y reintento |
| Vacía | `ElectionsGT-08-empadronamiento` | Programación, empadronamiento, padrón y ocupación |
| Vacía | `ElectionsGT-09-notificaciones` | Consulta y reintento de notificaciones |
| Vacía | `ElectionsGT-12-ciclo-completo` | Apertura, voto, cierre y publicación |
| Demostración | `ElectionsGT`, carpeta `04 Archivos` | Imágenes públicas y documentos privados |
| Demostración | `ElectionsGT-10-votacion` | Voto, escrutinio y resultados con 50 empadronados |

Cada petición de Postman indica en su nombre el estado esperado, por ejemplo
`21 Empadronarse dos veces (409)`. El detalle de la ejecución automática y manual está en
[`docs/pruebas-api.md`](../pruebas-api.md) y en la sección «Peticiones» del
[README del proyecto](../../README.md#peticiones).

## 2. Evidencia de las integraciones

### Notificaciones recibidas

![Correos de ElectionsGT recibidos en Gmail](evidencia_notificaciones_correo.png)

El servidor SMTP de Gmail entregó los correos en un buzón real (ADR 0007). Se ven estos trámites,
en orden:

1. Cuenta registrada.
2. Solicitud de partido recibida.
3. Partido `OBSERVADO`, con el motivo «El logotipo no es legible».
4. Corrección de partido recibida.
5. Partido `APROBADO`.
6. Solicitud de candidatura recibida.
7. Candidatura `APROBADO`.

Cada mensaje indica el trámite, el estado, el motivo cuando aplica y la fecha en hora de Guatemala.

### Archivos en el servicio de almacenamiento

![Bucket elections-gt en la consola de MinIO](evidencia_archivos_minio.png)

La consola de MinIO (`http://localhost:9001`) muestra el bucket `elections-gt` con acceso
`PRIVATE` y seis objetos: logotipos, documentación, fotografías y documentos legales de los
partidos y candidaturas inscritos (ADR 0005). Ningún objeto es público:

- Los objetos se nombran con un UUID, sin el nombre original ni datos del trámite.
- La base guarda solo los metadatos en `files.stored_file`.
- La API entrega cada archivo después de autorizarlo, en `GET /api/archivos/{id}` o en los
  endpoints de documentos de cada solicitud.

La descarga autorizada se comprueba en `05-partidos-candidaturas.http` (revisor 200, sin token
401) y en `demo/01-archivos.http` (documento privado 404). Las copias descargadas quedan en
`http/descargas/`, que Git ignora.

### Registro de notificaciones

![Tabla notifications.notification](evidencia_registro_notificaciones_en_base_datos.png)

La tabla `notifications.notification` registra cada notificación con:

- el destinatario;
- el trámite (`CUENTA`, `PARTIDO`, `CANDIDATURA` o `EMPADRONAMIENTO`);
- el estado del trámite y el motivo;
- el asunto;
- el estado de envío, los intentos y las fechas de creación y envío.

La captura incluye el empadronamiento confirmado (fila 10).

El mismo registro se consulta por la API, como administrador:

| Petición | Uso |
|---|---|
| `GET /api/notificaciones` | Notificaciones recientes con su estado de envío e intentos |
| `GET /api/notificaciones?estado=FALLIDA` | Filtrar por `PENDIENTE`, `ENVIADA` o `FALLIDA` |
| `POST /api/notificaciones/{id}/reintentos` | Reintentar una notificación `FALLIDA` |

Consulta equivalente en la base:

```sql
SELECT id, recipient_email, procedure_type, reference_id, procedure_status, reason,
       send_status, attempts, last_error, created_at, sent_at
FROM notifications.notification
ORDER BY id;
```

Para mostrar un envío `FALLIDA` y su reintento, ejecute la colección
`ElectionsGT-11-fallo-correo`, que arranca con `MAIL_PORT=1` y luego restaura el puerto.
