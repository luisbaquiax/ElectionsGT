# ElectionsGT

Backend de un proceso electoral simulado: inscripción de partidos y candidaturas,
empadronamiento, centros y mesas, voto, escrutinio y publicación de resultados. Es un monolito
modular con Java 25, Spring Boot y PostgreSQL, que se integra con el RENAP simulado, MinIO y un
servidor SMTP.

| Documento | Contenido |
|---|---|
| [README del proyecto](ElectionsGt/README.md) | Arranque con Docker Compose, datos de demostración, peticiones y su orden de ejecución |
| [Manual técnico](ElectionsGt/MANUAL_TECNICO.md) | Arquitectura, C4, modelo físico, ADR, estrategia de RENAP y modelo del voto |
| [Evidencia de funcionamiento](ElectionsGt/docs/evidencias/README.md) | Colección de peticiones, capturas de correos y archivos, y registro de notificaciones |

El código y toda la documentación están en [`ElectionsGt/`](ElectionsGt).
