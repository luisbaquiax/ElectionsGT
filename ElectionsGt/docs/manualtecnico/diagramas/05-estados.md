# Diagramas de estado

## Elección

Las transiciones las ejecuta el administrador; el sistema rechaza las que no cumplen su condición.

```mermaid
stateDiagram-v2
    [*] --> CONFIGURACION : crear
    CONFIGURACION --> PROGRAMADA : venció el límite de candidaturas y la elección está completa
    PROGRAMADA --> ABIERTA : llegó el inicio de la jornada
    ABIERTA --> CERRADA : llegó el cierre de la jornada y se ejecuta el escrutinio
    CERRADA --> PUBLICADA : se publican los resultados definitivos
    PUBLICADA --> [*]
```

| Estado | Operaciones permitidas |
|---|---|
| `CONFIGURACION` | Cambiar fechas; centros y mesas; inscribir, corregir y revisar solicitudes dentro de su plazo |
| `PROGRAMADA` | Empadronarse hasta el límite. Papeleta y estructura congeladas |
| `ABIERTA` | Votar hasta el cierre; consultar participación |
| `CERRADA` | Publicar resultados preliminares; consultar participación |
| `PUBLICADA` | Consultar resultados definitivos y exportarlos a PDF |

«Completa» significa: una candidatura presidencial aprobada, cada municipio con centros tiene una
candidatura a alcaldía aprobada, hay al menos un centro y cada centro tiene una mesa. Solo una
elección puede no estar `PUBLICADA` (`ux_election_single_open`).

## Partido y candidatura

Ambas solicitudes comparten el mismo flujo y el mismo historial (`review_history`).

```mermaid
stateDiagram-v2
    [*] --> PENDIENTE : el representante la registra dentro del plazo
    PENDIENTE --> APROBADO : el revisor la aprueba
    PENDIENTE --> OBSERVADO : el revisor la observa con motivo
    PENDIENTE --> RECHAZADO : el revisor la rechaza con motivo
    OBSERVADO --> PENDIENTE : el representante corrige y reenvía dentro del plazo
    APROBADO --> [*]
    RECHAZADO --> [*]
```

Solo se revisa con la elección en `CONFIGURACION`. Una solicitud `OBSERVADO` cuyo plazo vence
queda así y no participa. Cada revisión notifica al representante por correo.

## Resultados

```mermaid
stateDiagram-v2
    [*] --> SIN_PUBLICAR : escrutinio al cerrar la elección
    SIN_PUBLICAR --> PRELIMINAR : el administrador publica
    PRELIMINAR --> DEFINITIVO : el administrador verifica y publica
    DEFINITIVO --> [*]
```

Ambas publicaciones muestran el mismo conteo. Publicar el definitivo pasa la elección a
`PUBLICADA` en la misma transacción.

## Notificación

```mermaid
stateDiagram-v2
    [*] --> PENDIENTE : se registra el envío
    PENDIENTE --> ENVIADA : el servidor SMTP acepta el mensaje
    PENDIENTE --> FALLIDA : error del servidor, plantilla inválida o reinicio de la aplicación
    FALLIDA --> PENDIENTE : el administrador la reintenta
    ENVIADA --> [*]
```

Un fallo de envío nunca revierte el trámite que originó el correo (ADR 0007).
