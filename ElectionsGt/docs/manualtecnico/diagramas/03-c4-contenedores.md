# C4 · Nivel 2: contenedores

Piezas que se despliegan con Docker Compose y cómo se comunican.

![Captura del diagrama de contenedores de ElectionsGT](diagrama-contenedores.png)

## Detalles de cada contenedor

| Contenedor | Imagen | Datos | Notas |
|---|---|---|---|
| API ElectionsGT | Construida con el `Dockerfile` (Liberica JDK 25) | Sin estado; credenciales por `.env` | Caché en memoria (Caffeine) para catálogos de RENAP y token OAuth |
| PostgreSQL | `postgres:17-alpine` | Volumen `postgresql_data` | Restricciones y triggers protegen cupos, unicidad e inmutabilidad del voto |
| MinIO | `pgsty/minio:RELEASE.2026-08-04T00-00-00Z` | Volumen `minio_data` | Nada es público en el bucket: la API entrega cada archivo tras autorizarlo |

## Variantes de Compose

| Archivo | Agrega | Uso |
|---|---|---|
| `docker-compose.yml` | Los tres contenedores | Base, sin datos ficticios |
| `docker-compose.demo.yml` | `minio-init` y la migración `demo/sql` con volúmenes propios | Demostración con datos ficticios |
| `docker-compose.pruebas.yml` | Mailpit, Newman e IntelliJ HTTP Client | Pruebas de API sin correo real |
