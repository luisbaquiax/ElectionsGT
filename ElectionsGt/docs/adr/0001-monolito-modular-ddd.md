# ADR 0001: Monolito modular con DDD estratégico

## Estado

Aceptado.

## Contexto y decisión

La aplicación se mantiene como un único despliegue Spring Boot, dividido en
módulos Spring Modulith que representan contextos delimitados: `renap`,
`files`, `users`, `adminelectoral`, `voting` y `notifications`.

El módulo `adminelectoral` incluye la elección, calendario, centros, mesas,
padrón, partidos y candidaturas. Así las reglas de preparación y programación
se coordinan dentro del mismo módulo. La tabla `adminelectoral.election`
pertenece a este módulo.

Durante el desarrollo se reinicia la línea base de Flyway: V1 crea los esquemas
y V2 todas las tablas. Las bases creadas con las migraciones anteriores deben
recrearse antes de arrancar con esta versión; no es una migración incremental.
`shared` contiene únicamente preocupaciones transversales.

Cada módulo publica solo su API en `application/api`, declarada con
`@NamedInterface("api")`. Dominio, casos de uso, puertos y adaptadores son
internos; los demás módulos no los importan. Los módulos aún sin implementar
conservan temporalmente una API vacía en su paquete raíz. Las dependencias declaradas en `package-info.java` son acíclicas y
se verifican con `ApplicationModules.verify()`.

## Consecuencias

Se obtiene un límite explícito entre contextos sin introducir latencia ni la
complejidad operativa de servicios distribuidos.
