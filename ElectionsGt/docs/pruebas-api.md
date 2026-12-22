# Pruebas de la API

Las colecciones de Postman y los archivos `.http` recorren los flujos del sistema, con sus casos
negativos, y comprueban el estado HTTP y el código de error de cada respuesta.

## Ejecución automática

Requisitos: Docker Compose y un `.env` con `CLIENT_ID` y `CLIENT_SECRET` de RENAP. No hace falta
instalar Postman, Newman ni IntelliJ.

```sh
./pruebas-api/ejecutar.sh           # Postman y .http
./pruebas-api/ejecutar.sh postman   # solo las colecciones
./pruebas-api/ejecutar.sh http      # solo los .http
```

Termina con código 0 si todo pasa y con 1 si algo falla. Los reportes JUnit quedan en
`target/pruebas-api`.

| Variable | Uso |
|---|---|
| `APP_IMAGE` | Prueba una imagen existente, por ejemplo la publicada, sin construirla |
| `PAUSA_MS` | Pausa entre peticiones de Newman; 400 por defecto, por la cuota de RENAP |

## Entorno

`docker-compose.pruebas.yml` crea el proyecto `elections-gt-pruebas`, con volúmenes propios y sin
publicar puertos. Puede ejecutarse con la aplicación o la demostración levantadas: no usa sus
datos. Se borra al terminar y antes de cada base.

- **RENAP:** es el servicio real, con los CUI reservados para los fallos 503 y 504.
- **Correo:** lo recibe Mailpit, solo en este entorno. La aplicación y la demostración siguen
  usando el SMTP de `.env`.
- **Cuentas:** son ficticias y están en `docker-compose.pruebas.yml`, no en `.env`.

## Orden y flujos

Cada herramienta empieza con una base nueva. Dentro de una base, el orden es obligatorio.

| Base | Colección de Postman | Flujo |
|---|---|---|
| Limpia | `ElectionsGT`, sin `04 Archivos` | Registro, login, territorios, reloj, elección, centros y mesas |
| Limpia | `07-partidos-candidaturas` | Inscripción, observación, corrección, aprobación y rechazo |
| Limpia | `11-fallo-correo` | Correo caído, notificación fallida, reintento y rechazo |
| Limpia | `08-empadronamiento` | Programación, empadronamiento, padrón y ocupación |
| Limpia | `09-notificaciones` | Consulta de notificaciones |
| Limpia | `12-ciclo-completo` | Apertura, voto, cierre y publicación |
| Demostración | `ElectionsGT`, carpeta `04 Archivos` | Imágenes públicas y documentos privados |
| Demostración | `10-votacion` | Voto, escrutinio y resultados con 50 empadronados |

Los archivos `.http` están separados por base, en el orden de ejecución, y cada carpeta tiene su
ambiente en `http/http-client.env.json`:

| Carpeta | Base | Ambiente | Archivos |
|---|---|---|---|
| `http/produccion` | Sin datos de demostración (`docker-compose.yml`) | `dev` | `01` a `09` |
| `http/demo` | Con datos de demostración | `demo` | `01` a `03` |

## Ejecución manual

- **Postman:** importe las colecciones y siga el orden anterior. Para la 11, ejecute su primera
  carpeta con `MAIL_PORT=1` y la segunda después de restaurar el puerto y reiniciar.
- **IntelliJ:** elija el ambiente de la carpeta, `dev` o `demo`, y ejecute sus archivos en orden.

Hace falta `RELOJ_CONFIGURABLE=true`. `demo` trae las cuentas publicadas de la demostración. Las
claves de `dev` van en `http/http-client.private.env.json`, que Git ignora e IntelliJ combina con
el archivo público por nombre de ambiente. Créelo a partir de
`http/http-client.private.env.example.json`: `claveAdmin` y `claveRevisor` deben coincidir con
`ADMIN_PASSWORD` y `REVISOR1_PASSWORD` de `.env`, y `correo` es donde recibe las notificaciones. Cada recorrido se ejecuta una vez por
base, salvo la consulta de resultados.

## Archivos descargados

En IntelliJ, las descargas se guardan en `http/descargas/`, que Git ignora: logotipo, documentación
y fotografía en `produccion/05`, y el PDF de resultados en `produccion/09` y en `demo/01` a `03`. El
prefijo del nombre indica la carpeta, y cada ejecución reemplaza el archivo anterior. El script
automático no los guarda: el cliente de línea de comandos ignora las respuestas binarias, así que
ejecuta una copia de los `.http` sin las líneas `>>!`.

## Consultar resultados

`produccion/09-consultar-resultados.http` y `demo/03-consultar-resultados.http` consultan el estado
de la elección, la participación y los resultados, en JSON y en PDF. No piden login ni cambian
datos, así que se pueden repetir cuantas veces se quiera, una vez publicados los resultados por
`produccion/08-ciclo-completo.http` o `demo/02-votacion.http`. Cada uno consulta la elección de su
ambiente: `EG-PRUEBA` o `EG-2027`.
