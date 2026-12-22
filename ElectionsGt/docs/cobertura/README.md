# Reporte de cobertura de JaCoCo

JaCoCo 0.8.14 mide la cobertura en dos reportes separados, uno por tipo de prueba. Los dos se
generan con `./mvnw verify`.

## Resumen

| Reporte | Pruebas | Qué mide | Instrucciones | Ramas | Líneas | Métodos | Clases |
|---|---|---|---|---|---|---|---|
| Unitarias | `*Test` (Surefire) | Solo los casos de uso, `**/application/usecase/**` | **98 %** (4 594 de 4 681) | **98 %** (215 de 219) | 98 % (999 de 1 015) | 96 % (220 de 229) | 96 % (72 de 75) |
| Integración | `*IT` (Failsafe, con Testcontainers) | Toda la aplicación | **92 %** (12 261 de 13 207) | **72 %** (424 de 582) | 92 % (2 605 de 2 810) | 92 % (713 de 775) | 97 % (291 de 297) |

Los porcentajes se redondean hacia abajo, como en el reporte de JaCoCo.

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
