# Diagrama de arquitectura

ElectionsGT es un **monolito modular**: un solo despliegue de Spring Boot dividido en módulos de
Spring Modulith. Cada módulo es dueño de su esquema en PostgreSQL y publica en `application/api`
lo único que los demás pueden usar. `ArquitecturaTest` verifica que no haya dependencias fuera de
esas APIs ni ciclos.

## Módulos y dependencias

```mermaid
flowchart TB
    cliente["Clientes HTTP<br/>Postman, Swagger UI"]

    subgraph app["ElectionsGT (Spring Boot)"]
        direction TB
        users["<b>users</b><br/>Registro, login, JWT,<br/>personal precargado"]
        notifications["<b>notifications</b><br/>Correos y registro de envíos"]
        voting["<b>voting</b><br/>Voto, participación,<br/>escrutinio, resultados y PDF"]

        subgraph admin["<b>adminelectoral</b>"]
            direction LR
            eleccion["eleccion<br/>calendario y estados"]
            centros["centrosvotacion<br/>centros, mesas, ocupación"]
            padron["padron<br/>empadronamiento"]
            inscripcion["inscripcion<br/>partidos, candidaturas,<br/>revisiones"]
        end

        files["<b>files</b><br/>Metadatos y acceso<br/>a archivos"]
        renap["<b>renap</b><br/>Adaptador del registro<br/>de ciudadanos"]
        shared["<b>shared</b><br/>Errores, seguridad, CORS,<br/>paginación, reloj"]
    end

    renapExt[("RENAP simulado")]
    smtp[("Servidor SMTP")]
    minio[("MinIO")]
    db[("PostgreSQL")]

    cliente -->|"REST + JWT"| app

    users -->|"ICiudadanoLookup"| renap
    admin -->|"ICiudadanoLookup<br/>ITerritorioLookup"| renap
    admin -->|"IArchivoStorage"| files
    voting -->|"IEleccionLookup, IEleccionControl<br/>IPadronLookup, ICandidaturaLookup"| admin
    voting -->|"ITerritorioLookup"| renap
    notifications -->|"IUsuarioLookup"| users

    users -.->|"CuentaRegistrada"| notifications
    admin -.->|"PartidoEnviado, CandidaturaEnviada<br/>SolicitudRevisada, CiudadanoEmpadronado"| notifications
    admin -.->|"EleccionCerrada<br/>(síncrono, misma transacción)"| voting

    renap -->|"OAuth2 + HTTPS"| renapExt
    notifications -->|"SMTP + STARTTLS"| smtp
    files -->|"API S3"| minio
    app -->|"JDBC, un esquema por módulo"| db
```

- **Flecha continua:** llamada a una interfaz de `application/api` del módulo destino.
- **Flecha punteada:** evento publicado por el origen y escuchado por el destino. En el código, el
  que escucha depende del paquete `application/api/events` de quien publica.
- **`shared`:** todos los módulos lo usan; se omiten esas flechas para no saturar el diagrama.

| Módulo | Puede depender de |
|---|---|
| `users` | `renap :: api`, `shared` |
| `renap` | `shared` |
| `files` | `shared` |
| `adminelectoral` | `renap :: api`, `files :: api`, `shared` |
| `voting` | `adminelectoral :: api`, `:: enums`, `:: events`, `renap :: api`, `shared` |
| `notifications` | `users :: api`, `:: events`, `adminelectoral :: api`, `:: enums`, `:: events`, `shared` |

El grafo no tiene ciclos. `voting` necesita que `adminelectoral` le avise del cierre; para no
invertir la dependencia, `adminelectoral` publica `EleccionCerrada` y `voting` lo escucha.

## Capas dentro de un módulo

Cada módulo sigue arquitectura hexagonal con Vertical Slice Architecture (ADR 0011). Hay una
carpeta por operación en `usecases`, con su lógica en `application` y su endpoint REPR en `http`.
El ejemplo es el registro de ciudadanos en `users`.

```mermaid
flowchart LR
    subgraph slice["usecases/registrar (slice)"]
        endpoint["http<br/>RegistrarCiudadanoEndpoint<br/>Request / Response / HttpMapper"]
        usecase["application<br/>RegistrarCiudadanoUseCase<br/>Command / Validator / Result"]
        transaccion["application<br/>RegistrarCiudadanoTransaccion<br/>@Transactional"]
    end

    listener["infrastructure/events<br/>listeners de otros módulos"]

    subgraph aplicacion["application"]
        api["api<br/>IUsuarioLookup, eventos<br/>(contrato público)"]
        usuarioapi["UsuarioApi"]
        puertos["port/out<br/>IUsuarioRepository<br/>IPasswordHasher, ITokenIssuer"]
    end

    subgraph dominio["domain"]
        modelo["models<br/>Usuario, Rol"]
        errores["exceptions<br/>AccountAlreadyRegisteredException, …"]
    end

    subgraph salida["Adaptadores de salida (infrastructure)"]
        persistencia["persistence<br/>adapters, entities,<br/>repositories, mappers"]
        seguridad["security<br/>BCryptPasswordHasher<br/>JwtTokenIssuer"]
    end

    otro["API pública de otro módulo<br/>renap: ICiudadanoLookup"]

    endpoint --> usecase
    listener --> usecase
    usecase --> transaccion
    usecase --> otro
    transaccion --> modelo
    transaccion --> puertos
    usecase --> errores
    persistencia -. "implementa" .-> puertos
    seguridad -. "implementa" .-> puertos
    usuarioapi -. "implementa" .-> api
```

- El dominio no depende de Spring, HTTP ni JPA.
- Los casos de uso solo conocen puertos y APIs públicas; no saben de SQL, MinIO ni SMTP.
- `RegistrarCiudadanoUseCase` consulta RENAP sin transacción; la escritura va en
  `RegistrarCiudadanoTransaccion` (ADR 0004 y 0011).
- `adminelectoral` repite estas capas en cada subdominio (`eleccion`, `centrosvotacion`,
  `padron`, `inscripcion`) y comparte su API pública y la carpeta `comun`.
- `voting` usa SQL directo con `JdbcClient` en lugar de JPA (ADR 0010).
