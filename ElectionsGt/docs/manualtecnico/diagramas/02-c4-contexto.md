# C4 · Nivel 1: contexto

Quién usa ElectionsGT y con qué sistemas externos se comunica.

![Captura del diagrama de contexto de ElectionsGT](diagrama-contexto.png)

| Elemento | Responsabilidad |
|---|---|
| Público | Solo lectura anónima de información publicada. |
| Ciudadano | Cuenta propia con su CUI. El rol de representante no se asigna: se deriva de registrar un partido. |
| Revisor y administrador | Cuentas precargadas desde configuración externa, sin CUI. |
| RENAP simulado | Fuente de verdad de identidad, habilitación, edad y municipio. Se consulta bajo demanda, sin réplica local (ADR 0004). |
| Servidor SMTP | Servicio externo de correo (ADR 0007). Un fallo no revierte el trámite. |
| Almacenamiento | Servicio externo al backend; la base solo guarda metadatos (ADR 0005). |
