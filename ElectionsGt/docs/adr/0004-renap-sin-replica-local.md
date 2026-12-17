# ADR 0004: RENAP sin réplica local

## Estado

Aceptado.

## Decisión

RENAP se consume mediante un adaptador remoto y no mantiene un esquema ni una
réplica local de ciudadanos. Solo se conservan los identificadores y datos que
pertenecen a los módulos electorales.

## Consecuencias

Se reduce el riesgo de desactualización y de almacenamiento innecesario de
datos personales; la disponibilidad y los contratos del proveedor se aíslan
dentro del módulo `renap`.

## Detalles de la integración

- **Vigencia:** cada registro consulta RENAP en el momento; no hay caché de
  ciudadanos. Solo se conserva en memoria el token OAuth, que se renueva un
  minuto antes de vencer y una sola vez ante peticiones simultáneas.
- **Datos personales:** se usa `QUERY /v1/citizens` para que el CUI viaje en el
  cuerpo y no en la URL. De RENAP no se guarda nada al registrar una cuenta.
- **Fallos:** indisponibilidad y errores del proveedor responden 503 con
  `Retry-After` cuando RENAP lo indica; el tiempo agotado responde 504. El límite
  `RENAP_TIEMPO_TOTAL` cubre juntos la obtención del token y la consulta.
- **Consistencia:** la consulta ocurre antes de escribir y fuera de transacciones,
  así que un fallo no deja cuentas parciales ni retiene conexiones.
