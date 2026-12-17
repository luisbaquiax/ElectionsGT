-- Un esquema por módulo: cada módulo es dueño de sus datos.
-- Reglas: (1) cada tabla se crea calificada con el esquema de su módulo,
--         (2) no hay claves foráneas entre esquemas de módulos distintos
--             (las referencias entre módulos son columnas simples validadas por la API pública del módulo dueño),
--         (3) "renap" no tiene esquema: es solo un adapter sin persistencia.
-- El esquema "shared" lo crea Flyway (spring.flyway.schemas=shared) y guarda también su historial.

CREATE SCHEMA IF NOT EXISTS shared;
CREATE SCHEMA IF NOT EXISTS users;
CREATE SCHEMA IF NOT EXISTS adminelectoral;
CREATE SCHEMA IF NOT EXISTS files;
CREATE SCHEMA IF NOT EXISTS voting;
CREATE SCHEMA IF NOT EXISTS notifications;
