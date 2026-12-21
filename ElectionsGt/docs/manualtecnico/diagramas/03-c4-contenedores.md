# C4 · Nivel 2: contenedores

Piezas que se despliegan con Docker Compose y cómo se comunican.

```mermaid
C4Container
    title Contenedores de ElectionsGT

    Person(usuario, "Usuarios", "Público, ciudadanos, revisores y administrador mediante un cliente HTTP")

    System_Boundary(compose, "Docker Compose, red elections-gt") {
        Container(api, "API ElectionsGT", "Java 25, Spring Boot 4.2, Spring Modulith", "REST, OpenAPI, JWT, Problem Details. Puerto 8080")
        ContainerDb(db, "PostgreSQL 17", "Flyway V1 y V2", "Un esquema por módulo: shared, users, adminelectoral, files, voting, notifications")
        ContainerDb(minio, "MinIO", "pgsty/minio, API S3", "Bucket privado elections-gt. Puertos 9000 y 9001")
    }

    System_Ext(renap, "RENAP simulado", "REST, OAuth2, Problem Details")
    System_Ext(smtp, "Servidor SMTP", "Cuenta de correo real")

    Rel(usuario, api, "Peticiones", "HTTPS, JSON, PDF, multipart")
    Rel(api, db, "Lee y escribe", "JDBC, HikariCP")
    Rel(api, minio, "Sube, descarga y elimina objetos", "HTTP, SDK io.minio")
    Rel(api, renap, "Token y consultas", "HTTPS, QUERY y GET")
    Rel(api, smtp, "Envía correos en otro hilo", "SMTP, STARTTLS")

    UpdateLayoutConfig($c4ShapeInRow="3", $c4BoundaryInRow="1")
```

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
