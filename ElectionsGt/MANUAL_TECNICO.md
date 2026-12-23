# Manual técnico de ElectionsGT

Backend de un proceso electoral simulado: inscripción de partidos y candidaturas, empadronamiento,
centros y mesas, voto, escrutinio y publicación de resultados. Es un monolito modular con Java 25,
Spring Boot y PostgreSQL.

Para levantarlo, ejecutar las peticiones y cargar los datos de demostración, consulte el
[README](README.md). Las rutas de este manual son relativas a esta carpeta.

## Contenido

1. [Tecnologías](#1-tecnologías)
2. [Arquitectura](#2-arquitectura)
3. [C4 de contexto y de contenedores](#3-c4-de-contexto-y-de-contenedores)
4. [Diagramas adicionales](#4-diagramas-adicionales)
5. [Modelo físico de tablas](#5-modelo-físico-de-tablas)
6. [Decisiones de arquitectura (ADR)](#6-decisiones-de-arquitectura-adr)
7. [Estrategia de integración con RENAP](#7-estrategia-de-integración-con-renap)
8. [Modelo de consistencia y privacidad del voto](#8-modelo-de-consistencia-y-privacidad-del-voto)
9. [Organización del código](#9-organización-del-código)
10. [Seguridad y errores](#10-seguridad-y-errores)
11. [Despliegue y configuración](#11-despliegue-y-configuración)
12. [Pruebas](#12-pruebas) (incluye la cobertura de JaCoCo)

---

## 1. Tecnologías

| Área | Tecnología |
|---|---|
| Lenguaje y framework | Java 25, Spring Boot 4.2, Spring Modulith 2.2 |
| Persistencia | PostgreSQL 17, Flyway, Spring Data JPA; SQL directo con `JdbcClient` en `voting` |
| Seguridad | Spring Security, JWT HS256, BCrypt |
| Integraciones | RENAP simulado (REST + OAuth2), MinIO (API S3, SDK `io.minio`), SMTP (JavaMail + Thymeleaf) |
| Documentos | OpenPDF para el PDF de resultados |
| Caché | Caffeine para los catálogos territoriales |
| API | REST con Problem Details (RFC 9457), OpenAPI y Swagger UI |
| Contenedores | Docker multi-stage (Maven → Liberica JDK 25), Docker Compose |
| Pruebas | JUnit 5, Mockito, MockMvc, Testcontainers, cliente HTTP de IntelliJ, Postman y Newman |

## 2. Arquitectura

**Diagrama:** [01-arquitectura.md](docs/manualtecnico/diagramas/01-arquitectura.md)

Es un monolito modular: un solo despliegue dividido en seis módulos de Spring Modulith más
`shared`. Cada módulo es un contexto delimitado, dueño de su esquema de PostgreSQL, y publica en
`application/api` lo único que los demás pueden usar.

| Módulo | Responsabilidad | Esquema |
|---|---|---|
| `renap` | Adaptador del RENAP simulado: ciudadanos y catálogos | Ninguno |
| `users` | Registro de ciudadanos, login, JWT, personal precargado | `users` |
| `files` | Metadatos y acceso autorizado a archivos en MinIO | `files` |
| `adminelectoral` | Elección, calendario, centros, mesas, padrón, partidos, candidaturas y revisiones | `adminelectoral` |
| `voting` | Participación, papeletas, escrutinio y resultados | `voting` |
| `notifications` | Registro, envío y reintento de correos | `notifications` |
| `shared` | Errores, seguridad, CORS, paginación, idempotencia, reloj | `shared` |

- Las dependencias entre módulos son acíclicas: se declaran en cada `package-info.java` y las
  verifican `ApplicationModules.verify()` y `ArquitecturaTest`.
- Los módulos se comunican con llamadas síncronas a interfaces públicas y con eventos.
- No hay claves foráneas ni asociaciones JPA entre esquemas.
- Dentro de cada módulo se usa arquitectura hexagonal (`domain`, `application`,
  `infrastructure`) con Vertical Slice Architecture: un slice por operación en `usecases`, con
  su lógica de aplicación y su endpoint REPR (ADR 0011, sección 9).

La justificación de los límites está en el ADR 0001 (sección 6).

## 3. C4 de contexto y de contenedores

| Nivel | Diagrama | Muestra |
|---|---|---|
| 1. Contexto | [02-c4-contexto.md](docs/manualtecnico/diagramas/02-c4-contexto.md) | Público, ciudadano (y representante), revisor y administrador; RENAP simulado, SMTP y almacenamiento de objetos |
| 2. Contenedores | [03-c4-contenedores.md](docs/manualtecnico/diagramas/03-c4-contenedores.md) | API Spring Boot, PostgreSQL 17 y MinIO dentro de Docker Compose; RENAP y SMTP externos |

## 4. Diagramas adicionales

| Diagrama | Contenido |
|---|---|
| [05-estados.md](docs/manualtecnico/diagramas/05-estados.md) | Estados de la elección, de partidos y candidaturas, de la publicación de resultados y de las notificaciones |
| [06-secuencias.md](docs/manualtecnico/diagramas/06-secuencias.md) | Registro con RENAP, empadronamiento con cupo concurrente, emisión del voto, y cierre con escrutinio |

El índice de todos los diagramas está en
[diagramas/README.md](docs/manualtecnico/diagramas/README.md). Están en Mermaid y se
muestran al abrir los archivos en GitHub o en un editor con soporte de Mermaid.

## 5. Modelo físico de tablas

**Diagrama:** [04-modelo-fisico.md](docs/manualtecnico/diagramas/04-modelo-fisico.md)

Muestra las 14 tablas con sus columnas, tipos y claves. Las claves foráneas reales van con línea
continua; las referencias entre módulos, que no tienen clave foránea, van punteadas. Las
restricciones `CHECK`, los índices únicos parciales y los triggers van en tablas, por esquema.

Fuente: [`V1__create_schemas.sql`](src/main/resources/db/migration/V1__create_schemas.sql)
y [`V2__create_tables.sql`](src/main/resources/db/migration/V2__create_tables.sql).

## 6. Decisiones de arquitectura (ADR)

| ADR | Decisión | Requisito del enunciado |
|---|---|---|
| [0001](docs/adr/0001-monolito-modular-ddd.md) | Monolito modular y límites de los módulos | **ADR de límites** |
| [0002](docs/adr/0002-idempotencia.md) | Idempotencia de escrituras | |
| [0003](docs/adr/0003-preparacion-microservicios.md) | Preparación para extraer microservicios | Complementa los límites |
| [0004](docs/adr/0004-renap-sin-replica-local.md) | Estrategia de integración con RENAP | **Estrategia de integración con RENAP** |
| [0005](docs/adr/0005-almacenamiento-de-archivos.md) | Almacenamiento de archivos compatible con S3 | **Selección de servicio externo: archivos** |
| [0006](docs/adr/0006-asignacion-de-mesas.md) | Asignación de mesas al empadronar | Criterio de asignación |
| [0007](docs/adr/0007-correo-electronico.md) | Envío de correo por SMTP | **Selección de servicio externo: notificaciones** |
| [0008](docs/adr/0008-privacidad-y-consistencia-del-voto.md) | Privacidad y consistencia del voto | **Modelo de consistencia y privacidad del voto** |
| [0009](docs/adr/0009-pdf-de-resultados.md) | Exportación de resultados a PDF | |
| [0010](docs/adr/0010-sql-directo-en-voting.md) | SQL directo en la persistencia de `voting` | |
| [0011](docs/adr/0011-vertical-slice-architecture.md) | Vertical Slice Architecture dentro de cada módulo | |

### Selección de servicios externos

Cada ADR compara al menos dos alternativas:

| Servicio | Elegido | Alternativas comparadas |
|---|---|---|
| Archivos (0005) | `pgsty/minio`, fork comunitario de MinIO en un contenedor | RustFS; servicio en la nube |
| Notificaciones (0007) | SMTP de una cuenta real (Gmail) | Mailpit en un contenedor; proveedor con API (SendGrid, Resend) |

Mailpit se usa solo en el entorno de pruebas automáticas.

## 7. Estrategia de integración con RENAP

**Documento:** [ADR 0004](docs/adr/0004-renap-sin-replica-local.md)

| Aspecto | Decisión |
|---|---|
| Estrategia | Híbrida. Ciudadanos: consulta bajo demanda, sin copia local. Catálogos: copia en memoria con Caffeine, que vence a las 12 horas. |
| Duplicados | Sin copia de ciudadanos no hay nada que conciliar. El CUI es la clave natural, con restricciones únicas en cuentas, padrón, candidaturas, representantes y participación. El adaptador comprueba que RENAP devuelva el CUI consultado. |
| Vigencia | Cada trámite consulta RENAP en el momento. El municipio y la habilitación quedan fijos al empadronarse (`verified_at`). El login es local y no consulta RENAP. |
| Errores de conexión | 503 `renap-no-disponible` (con `Retry-After`), 504 `renap-tiempo-agotado` y 503 `renap-respuesta-invalida`. La consulta ocurre fuera de transacciones, sin reintentos automáticos y sin dejar operaciones incompletas. |
| Datos personales | Solo se guarda lo indispensable. El CUI viaja en el cuerpo de `QUERY /v1/citizens` y no en la URL. PostgreSQL no lo escribe en sus logs. Las credenciales vienen del entorno. |

## 8. Modelo de consistencia y privacidad del voto

**Documento:** [ADR 0008](docs/adr/0008-privacidad-y-consistencia-del-voto.md).
Secuencia en [06-secuencias.md](docs/manualtecnico/diagramas/06-secuencias.md#emisión-del-voto).

**Una sola papeleta por ciudadano.**
- `uq_participation (election_id, citizen_cui)` y la inserción con `ON CONFLICT DO NOTHING`
  garantizan una participación aunque lleguen votos simultáneos; los demás responden 409
  `ya-voto`.
- Participación, papeleta y selecciones se confirman en la misma transacción.
- El cierre de la elección espera a los votos en curso, gracias a un bloqueo compartido para
  votar y uno exclusivo para cerrar, y los incluye en el escrutinio.
- Los triggers impiden modificar o eliminar votos.

**Sin relación entre ciudadano y selecciones.**
- `voting.participation` guarda quién votó y en qué mesa.
- `voting.ballot` guarda un UUID aleatorio, la elección, el municipio y las selecciones, sin
  ciudadano, mesa ni fecha.
- Votar no publica eventos ni envía correos, y los objetos del voto no se escriben en los logs.
- El ADR documenta los límites que quedan: municipios con una sola papeleta y acceso
  administrativo a la base.

## 9. Organización del código

```text
src/main/java/com/luisbaquiax/electionsgt/modules/
├── <módulo>/
│   ├── domain/
│   │   ├── models/             entidades y objetos de valor, sin Spring, HTTP ni JPA
│   │   ├── services/           políticas del dominio que no son una entidad
│   │   └── exceptions/         una excepción por error (PartyNameTakenException, …)
│   ├── application/
│   │   ├── api/                contrato público: interfaces, records, events, enums
│   │   ├── XApi                implementación del contrato público
│   │   ├── port/out/           puertos de salida, internos
│   │   └── readmodel/          vistas compartidas por varios slices
│   ├── usecases/
│   │   ├── validators/         reglas compartidas por varios slices
│   │   ├── helpers/            apoyo técnico compartido por varios slices
│   │   └── <operación>/        un slice por operación
│   │       ├── application/    Command o Query, Validator, UseCase, Transaccion, Result
│   │       └── http/           Endpoint, Request, Response, HttpMapper
│   └── infrastructure/
│       ├── persistence/        adapters, entities, repositories, mappers
│       └── events/             listeners de eventos de otros módulos
└── adminelectoral/
    ├── eleccion/ centrosvotacion/ padron/ inscripcion/   subdominios con sus propias capas
    ├── comun/                  lo que usan dos o más subdominios
    └── application/api/        API pública común del módulo
```

Ejemplo de un slice completo, `adminelectoral/inscripcion/usecases/partido/inscribir`:

| Carpeta | Clase | Responsabilidad |
|---|---|---|
| `http` | `InscribirPartidoEndpoint` | Ruta, rol, multipart y código 201 |
| `http` | `InscribirPartidoRequest` / `Response` | Campos y Bean Validation |
| `http` | `InscribirPartidoHttpMapper` | Request → Command y Result → Response |
| `application` | `InscribirPartidoCommand` | Datos de entrada del caso de uso |
| `application` | `InscribirPartidoValidator` | Orquesta las reglas: plazo, nombre único y representante único |
| `application` | `InscribirPartidoUseCase` | Valida, sube los archivos a MinIO y llama a la transacción |
| `application` | `InscribirPartidoTransaccion` | `@Transactional`: bloquea la elección, revalida, guarda y registra el historial |
| `application` | `InscribirPartidoResult` | Lo que produce el caso de uso |

- Cada operación tiene su propio Request, Command, Result y Response, aunque los atributos se
  repitan.
- Las reglas compartidas, como `ReglaNombrePartidoUnico`, están en `partido/validators`.
- Las transacciones nunca envuelven llamadas a RENAP, MinIO ni SMTP. En los casos de uso que
  hacen esas llamadas, la escritura va en `XTransaccion`.
- Cada error tiene su propia excepción, que hereda de la base de `shared` y fija su código
  estable.

- Las migraciones están en
  [`src/main/resources/db/migration`](src/main/resources/db/migration).
- Los datos de demostración están en [`demo/sql`](demo/sql) y no forman parte del
  `.jar`.

## 10. Seguridad y errores

**Autenticación.** `POST /api/auth/login` emite un JWT HS256 con el id del usuario, su rol y, para
ciudadanos, su CUI. Cada cuenta tiene un solo rol: `ADMINISTRADOR_ELECTORAL`, `REVISOR_ELECTORAL`
o `CIUDADANO`. El representante no es un rol: es el ciudadano que registró el partido. El personal
se precarga desde variables de entorno.

**Errores.** Todas las respuestas de error usan `application/problem+json` con un `codigo` estable
en kebab-case, la ruta (`instance`) y un `traceId`.
- Las excepciones heredan de `ElectionsException` y llevan un `ErrorType` sin conocer HTTP.
- Solo `GlobalExceptionHandler` traduce ese tipo a un estado:

| `ErrorType` | HTTP |
|---|---|
| Validación | 400 |
| No autenticado | 401 |
| Prohibido | 403 |
| No encontrado | 404 |
| Conflicto | 409 |
| Regla de negocio | 422 |
| Servicio externo | 503 |
| Tiempo agotado de un servicio externo | 504 |

- Los handlers de Spring Security usan la misma fábrica de Problem Details.
- Los errores de restricciones de base de datos se traducen en el adaptador dueño, sin exponer
  SQL.

## 11. Despliegue y configuración

| Archivo | Uso |
|---|---|
| [`Dockerfile`](Dockerfile) | Imagen multi-stage de la aplicación |
| [`docker-compose.yml`](docker-compose.yml) | Aplicación, PostgreSQL y MinIO, sin datos ficticios |
| [`docker-compose.demo.yml`](docker-compose.demo.yml) | Agrega los datos de demostración y los archivos en MinIO |
| [`docker-compose.pruebas.yml`](docker-compose.pruebas.yml) | Entorno aislado con Mailpit, Newman y el cliente HTTP de IntelliJ |
| [`.env.example`](.env.example) | Variables necesarias, sin valores secretos |
| [`scripts/publicar-imagen.sh`](scripts/publicar-imagen.sh) | Construye y publica una versión en Docker Hub |
| [`scripts/arrancar-desde-docker-hub.sh`](scripts/arrancar-desde-docker-hub.sh) | Levanta el sistema con una versión publicada, sin construir |

Grupos de variables de entorno:

| Grupo | Variables |
|---|---|
| Base de datos | `SPRING_DATASOURCE_*`, `POSTGRES_PORT`, `DB_POOL_MAX` |
| Seguridad | `JWT_SECRET`, `JWT_EXPIRATION`, `CORS_ALLOWED_ORIGINS` |
| Personal precargado | `ADMIN_*` y `REVISOR*_*` |
| RENAP | `RENAP_URL`, `CLIENT_ID`, `CLIENT_SECRET`, `RENAP_TIEMPO_*`, `RENAP_VIGENCIA_CATALOGOS` |
| Correo | `MAIL_*` |
| Almacenamiento | `MINIO_*` |
| Utilidades | `SWAGGER_HABILITADO`, `RELOJ_CONFIGURABLE` (reloj simulado para pruebas), `DEMO_DURACION_JORNADA` |

### Imagen versionada

La imagen se publica en Docker Hub como
[`luisbaquiax/elections-gt`](https://hub.docker.com/r/luisbaquiax/elections-gt).

| Aspecto | Decisión |
|---|---|
| Etiquetas | Una por versión, con versionado semántico (`1.0.0`), más `latest` |
| Trazabilidad | Etiqueta de Git `v<versión>`; la imagen guarda versión y commit como etiquetas OCI |
| Inmutabilidad | Una versión publicada no se reemplaza; una corrección es una versión nueva |
| Configuración | Ningún secreto en la imagen: Compose inyecta `.env` al arrancar el contenedor |

El arranque desde la imagen publicada está en la sección «Imagen en Docker Hub» del
[README](README.md#imagen-en-docker-hub). La evidencia está en
[`docs/dockerhub`](docs/dockerhub/evidencia-docker-hub.png).

Los secretos van solo en `.env`, que Git ignora. Los comandos de arranque están en el
[README del proyecto](README.md#arranque-con-docker-compose).

## 12. Pruebas

```sh
./mvnw verify               # unitarias y de integración; requiere Docker
./pruebas-api/ejecutar.sh   # colecciones .http y Postman en un entorno aislado
```

| Tipo | Ejemplos |
|---|---|
| Unitarias de dominio y casos de uso | `EleccionTest`, `CalendarioTest`, `EmitirVotoUseCaseTest`, `AsignadorMesaTest`, `RegistrarCiudadanoUseCaseTest` |
| Adaptadores | `RenapCiudadanoAdapterTest`, `MinioObjetoStorageTest`, `SmtpCorreoSenderTest` |
| De API con MockMvc | `AccesoIT`, `PartidosIT`, `PadronIT`, `VotacionIT`: validaciones, errores, 401 y 403 |
| Arquitectura | `ArquitecturaTest`: límites de Modulith y persistencia interna de cada módulo |

Pruebas de integración con Testcontainers (PostgreSQL y Flyway) que pide el enunciado:

| Requisito | Prueba |
|---|---|
| No se excede la capacidad de una mesa ante empadronamientos concurrentes | `ConcurrenciaPadronIT.nuncaExcedeLaCapacidadDeLasMesas` |
| Una sola papeleta por ciudadano ante solicitudes simultáneas | `ConcurrenciaVotoIT.elMismoCiudadanoDejaUnaParticipacionYUnaPapeleta` |
| Restricción de integridad de la base de datos | `ConcurrenciaSolicitudesIT.dosPartidosConElMismoNombreDejanUno` |

`ConcurrenciaVotoIT.elCierreEsperaAlVotoEnCursoYLoCuenta` comprueba además que el cierre incluya
los votos en curso.

### Cobertura de JaCoCo

| Reporte | Instrucciones | Ramas | Mínimo exigido por `verify` |
|---|---|---|---|
| Unitarias (parte `application` de cada slice) | 86 % | 98 % | 80 % de líneas y ramas |
| Integración (toda la aplicación) | 94 % | 72 % | Sin mínimo |

El detalle, las exclusiones y las capturas de los reportes están en
[`docs/cobertura`](docs/cobertura/README.md).

La colección de peticiones y la evidencia de las integraciones están en
[`docs/evidencias`](docs/evidencias/README.md). La ejecución automática se describe
en [`docs/pruebas-api.md`](docs/pruebas-api.md).
