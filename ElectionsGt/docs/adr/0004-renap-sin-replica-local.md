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
- **Catálogos territoriales:** departamentos y municipios no son datos personales y
  cambian poco, así que se guardan en memoria con Caffeine durante
  `RENAP_VIGENCIA_CATALOGOS` (12 horas por defecto). No hay tablas: se vuelven a pedir
  al vencer o al reiniciar, y un cambio en RENAP puede tardar ese tiempo en verse.
- **Cuota:** RENAP admite 60 solicitudes por minuto. Cada catálogo se pide completo en
  una llamada, en vez de una por municipio. Los códigos se buscan en esa copia, de modo
  que los inexistentes no gastan la cuota que también usa el registro de ciudadanos.
- **Errores en la caché:** solo se guardan catálogos completos y válidos; después de un
  fallo, la siguiente consulta vuelve a llamar a RENAP.
- **Datos personales:** se usa `QUERY /v1/citizens` para que el CUI viaje en el
  cuerpo y no en la URL. De RENAP no se guarda nada al registrar una cuenta.
- **Nombre del candidato:** es la única copia. Se guarda en la candidatura al inscribirla o
  corregirla, porque la papeleta y los resultados la muestran y no deben depender de RENAP.
  Es público solo cuando la candidatura se aprueba; un cambio posterior en RENAP no se refleja.
- **Fallos:** indisponibilidad y errores del proveedor responden 503 con
  `Retry-After` cuando RENAP lo indica; el tiempo agotado responde 504. El límite
  `RENAP_TIEMPO_TOTAL` cubre juntos la obtención del token y la consulta.
- **Consistencia:** la consulta ocurre antes de escribir y fuera de transacciones,
  así que un fallo no deja cuentas parciales ni retiene conexiones.
