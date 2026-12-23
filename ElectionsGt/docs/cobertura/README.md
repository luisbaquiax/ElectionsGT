# Reporte de cobertura de JaCoCo

JaCoCo 0.8.14 mide la cobertura en dos reportes separados, uno por tipo de prueba. Los dos se
generan con `./mvnw verify`.

## Resumen

| Reporte | Pruebas | Qué mide | Instrucciones | Ramas | Líneas | Métodos | Clases |
|---|---|---|---|---|---|---|---|
| Unitarias | `*Test` (Surefire) | La parte `application` de cada slice, `**/usecases/**/application/**` | **86 %** (6 179 de 7 110) | **98 %** (172 de 175) | 87 % (1 263 de 1 449) | 82 % (269 de 326) | 86 % (171 de 197) |
| Integración | `*IT` (Failsafe, con Testcontainers) | Toda la aplicación | **94 %** (17 048 de 18 048) | **72 %** (409 de 568) | 94 % (3 684 de 3 916) | 92 % (979 de 1 053) | 96 % (571 de 591) |

Los porcentajes se redondean hacia abajo, como en el reporte de JaCoCo. Las cifras corresponden
a la estructura de slices (ADR 0011). Las unitarias incluyen ahora Command, Query, Result y
Transaccion de cada slice; por eso sus instrucciones bajaron del 98 % al 86 %, aunque las ramas
siguen en 98 %.

## Umbrales del build

`./mvnw verify` falla si la cobertura de las unitarias baja de estos mínimos, definidos en el
`pom.xml`:

| Reporte | Líneas | Ramas | Propiedades |
|---|---|---|---|
| Unitarias | 80 % | 80 % | `jacoco.minimo.unitarias`, `jacoco.minimo.ramas` |
| Integración | Sin mínimo | Sin mínimo | `jacoco.minimo.integracion`, `jacoco.minimo.ramas.integracion` |

Las unitarias tienen un mínimo porque prueban la lógica de cada caso de uso de forma aislada. Las
de integración recorren la aplicación de punta a punta. Su reporte muestra qué partes ejercitan
los flujos reales, pero no se le exige un mínimo: cubrir así cada rama de los adaptadores sería
lento y frágil.

## Exclusiones

Se excluyen las clases sin lógica que probar:

| Patrón | Contenido |
|---|---|
| `**/config/**` | Configuración de Spring |
| `**/dto/**` | Objetos de transferencia |
| `**/models/**` | Modelos de datos |
| `**/mappers/*Impl.class` | Mappers generados por MapStruct |
| `**/*Application.class` | Clase principal |

## Capturas

Total del reporte de pruebas unitarias, en `target/site/jacoco/index.html`:

![Reporte de JaCoCo de las pruebas unitarias](test-unit-evidencia.png)

Total del reporte de pruebas de integración, en `target/site/jacoco-it/index.html`:

![Reporte de JaCoCo de las pruebas de integración](test-integracion-evidencia.png)

## Regenerar los reportes

Requiere Docker, porque las pruebas de integración levantan PostgreSQL con Testcontainers.

```sh
./mvnw verify
```

| Reporte | HTML | Datos crudos |
|---|---|---|
| Unitarias | `target/site/jacoco/index.html` | `target/jacoco.exec`, `jacoco.csv`, `jacoco.xml` |
| Integración | `target/site/jacoco-it/index.html` | `target/jacoco-it.exec`, `jacoco.csv`, `jacoco.xml` |

Abra `index.html` en el navegador desde esa carpeta. La página necesita la carpeta
`jacoco-resources/` y las páginas de cada paquete que están a su lado. Los reportes no se
versionan: se generan en `target/`, que Git ignora, y juntos pesan cerca de 10 MB.
