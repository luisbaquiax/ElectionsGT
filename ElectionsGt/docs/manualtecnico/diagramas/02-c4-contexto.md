# C4 · Nivel 1: contexto

Quién usa ElectionsGT y con qué sistemas externos se comunica.

```mermaid
C4Context
    title Contexto del sistema ElectionsGT

    Person(publico, "Público", "Consulta sin cuenta partidos, candidaturas aprobadas, participación y resultados publicados")
    Person(ciudadano, "Ciudadano", "Se registra, se empadrona y vota. Si registra un partido, es su representante")
    Person(revisor, "Revisor electoral", "Aprueba, observa o rechaza partidos y candidaturas")
    Person(admin, "Administrador electoral", "Gestiona elección, centros, mesas, estados, resultados y reportes")

    System(egt, "ElectionsGT", "API REST del proceso electoral simulado, monolito modular")

    System_Ext(renap, "RENAP simulado", "Ciudadanos y catálogos territoriales. OAuth2 client credentials")
    System_Ext(smtp, "Servidor SMTP", "Cuenta de correo real que entrega las notificaciones")
    System_Ext(s3, "Almacenamiento de objetos", "MinIO, API S3. Logotipos, fotografías y documentos")

    Rel(publico, egt, "Consulta", "HTTPS, JSON, PDF")
    Rel(ciudadano, egt, "Usa", "HTTPS, JSON, JWT")
    Rel(revisor, egt, "Revisa solicitudes", "HTTPS, JSON, JWT")
    Rel(admin, egt, "Administra", "HTTPS, JSON, JWT")

    Rel(egt, renap, "Verifica CUI, habilitación y territorio", "HTTPS, JSON")
    Rel(egt, smtp, "Envía correos", "SMTP, STARTTLS")
    Rel(egt, s3, "Guarda y lee archivos", "HTTP, API S3")
    Rel(smtp, ciudadano, "Entrega notificaciones", "Correo")

    UpdateLayoutConfig($c4ShapeInRow="4", $c4BoundaryInRow="1")
```

| Elemento | Responsabilidad |
|---|---|
| Público | Solo lectura anónima de información publicada. |
| Ciudadano | Cuenta propia con su CUI. El rol de representante no se asigna: se deriva de registrar un partido. |
| Revisor y administrador | Cuentas precargadas desde configuración externa, sin CUI. |
| RENAP simulado | Fuente de verdad de identidad, habilitación, edad y municipio. Se consulta bajo demanda, sin réplica local (ADR 0004). |
| Servidor SMTP | Servicio externo de correo (ADR 0007). Un fallo no revierte el trámite. |
| Almacenamiento | Servicio externo al backend; la base solo guarda metadatos (ADR 0005). |
