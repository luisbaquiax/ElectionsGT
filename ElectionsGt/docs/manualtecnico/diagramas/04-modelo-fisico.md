# Modelo físico de tablas

Fuente: `src/main/resources/db/migration/V1__create_schemas.sql` y `V2__create_tables.sql`.
Cada módulo es dueño de un esquema. `renap` no tiene esquema: solo es un adaptador.

## Diagrama

- **Línea continua:** clave foránea real en PostgreSQL.
- **Línea punteada:** referencia por id o CUI **sin** clave foránea. Entre módulos es una regla:
  la valida la API pública del módulo dueño (ADR 0001).

```mermaid
erDiagram
    app_user {
        bigint id PK "identity"
        varchar(50) username UK "CUI del ciudadano o usuario del personal"
        char(13) cui UK "solo ciudadanos"
        varchar(254) email
        varchar(100) password_hash "BCrypt"
        varchar(30) role "ADMINISTRADOR_ELECTORAL, REVISOR_ELECTORAL, CIUDADANO"
        boolean active
        timestamptz created_at
    }

    idempotency_key {
        bigint id PK
        bigint user_id UK "app_user, sin FK"
        varchar(100) idempotency_key UK
        varchar(10) http_method UK
        varchar(300) request_path UK
        char(64) request_hash "SHA-256 del cuerpo"
        int response_status
        text response_body
        timestamptz created_at
        timestamptz expires_at
    }

    election {
        bigint id PK
        varchar(30) code UK
        varchar(150) name
        timestamptz party_registration_deadline
        timestamptz candidacy_registration_deadline
        timestamptz voter_registration_deadline
        timestamptz voting_start "referencia de mayoría de edad"
        timestamptz voting_end
        varchar(15) status
        bigint version "bloqueo optimista"
        timestamptz created_at
        timestamptz updated_at
    }

    polling_center {
        bigint id PK
        bigint election_id UK "sin FK"
        varchar(30) code UK
        varchar(150) name
        varchar(250) address
        char(2) department_code "catálogo RENAP"
        char(4) municipality_code "catálogo RENAP"
        timestamptz created_at
    }

    polling_table {
        bigint id PK
        bigint center_id FK,UK "ON DELETE CASCADE"
        varchar(30) code UK
        int capacity
        int occupied
    }

    voter_registration {
        bigint id PK
        bigint election_id UK "sin FK"
        char(13) citizen_cui UK
        bigint table_id FK
        char(4) municipality_code "verificado en RENAP"
        boolean enabled "verificado en RENAP"
        timestamptz verified_at
        timestamptz registered_at
    }

    party {
        bigint id PK,UK
        bigint election_id UK "sin FK"
        varchar(100) name
        varchar(10) acronym
        char(8) phone
        char(13) representative_cui
        bigint logo_file_id "stored_file, sin FK"
        bigint documentation_file_id "stored_file, sin FK"
        varchar(12) status
        bigint version
        timestamptz created_at
        timestamptz updated_at
    }

    candidacy {
        bigint id PK
        bigint election_id FK
        bigint party_id FK
        char(13) citizen_cui
        varchar(200) candidate_name "tomado de RENAP"
        varchar(12) position "PRESIDENCIA, ALCALDIA"
        char(4) municipality_code "solo ALCALDIA"
        bigint photo_file_id "stored_file, sin FK"
        bigint legal_document_file_id "stored_file, sin FK"
        varchar(12) status
        bigint version
        timestamptz created_at
        timestamptz updated_at
    }

    review_history {
        bigint id PK
        bigint party_id FK "o candidacy_id, exactamente uno"
        bigint candidacy_id FK
        varchar(12) previous_status "NULL en la solicitud nueva"
        varchar(12) new_status
        varchar(500) reason
        bigint actor_user_id "app_user, sin FK"
        timestamptz acted_at
    }

    stored_file {
        bigint id PK
        varchar(63) bucket UK
        varchar(255) object_key UK "UUID"
        varchar(255) original_name
        varchar(100) content_type
        bigint size_bytes
        varchar(10) visibility "PUBLIC, PRIVATE"
        bigint uploaded_by_user_id "app_user, sin FK"
        timestamptz created_at
    }

    participation {
        bigint id PK
        bigint election_id UK "sin FK"
        char(13) citizen_cui UK
        bigint table_id "polling_table, sin FK"
        timestamptz voted_at
    }

    ballot {
        uuid id PK "gen_random_uuid"
        bigint election_id "sin FK"
        char(4) municipality_code
    }

    ballot_selection {
        uuid ballot_id PK,FK
        varchar(12) position PK
        bigint candidacy_id "NULL si es voto en blanco, sin FK"
        boolean is_blank
    }

    result_publication {
        bigint election_id PK "sin FK"
        varchar(15) status "SIN_PUBLICAR, PRELIMINAR, DEFINITIVO"
        timestamptz tallied_at
        timestamptz preliminary_published_at
        timestamptz definitive_published_at
    }

    result_tally {
        bigint id PK
        bigint election_id FK
        varchar(12) position
        varchar(15) scope_level "NACIONAL, DEPARTAMENTAL, MUNICIPAL"
        char(2) department_code
        char(4) municipality_code
        bigint candidacy_id "NULL si es voto en blanco, sin FK"
        bigint votes
    }

    notification {
        bigint id PK
        varchar(254) recipient_email
        varchar(30) procedure_type "CUENTA, PARTIDO, CANDIDATURA, EMPADRONAMIENTO"
        bigint reference_id "id del trámite, sin FK"
        varchar(20) procedure_status
        varchar(500) reason
        varchar(150) subject
        jsonb data "datos de la plantilla"
        varchar(10) send_status "PENDIENTE, ENVIADA, FALLIDA"
        int attempts
        varchar(500) last_error
        timestamptz created_at
        timestamptz sent_at
    }

    polling_center ||--o{ polling_table : "center_id"
    polling_table ||--o{ voter_registration : "table_id"
    party ||--o{ candidacy : "party_id, election_id"
    party |o--o{ review_history : "party_id"
    candidacy |o--o{ review_history : "candidacy_id"
    ballot ||--|{ ballot_selection : "ballot_id"
    result_publication ||--o{ result_tally : "election_id"

    election ||..o{ polling_center : "election_id"
    election ||..o{ voter_registration : "election_id"
    election ||..o{ party : "election_id"
    election ||..o| result_publication : "election_id"
    election ||..o{ participation : "election_id"
    election ||..o{ ballot : "election_id"
    app_user ||..o{ party : "representative_cui"
    app_user ||..o{ voter_registration : "citizen_cui"
    app_user ||..o{ participation : "citizen_cui"
    app_user ||..o{ review_history : "actor_user_id"
    app_user ||..o{ stored_file : "uploaded_by_user_id"
    app_user ||..o{ idempotency_key : "user_id"
    stored_file ||..o{ party : "logo y documentación"
    stored_file ||..o{ candidacy : "foto y documento legal"
    polling_table ||..o{ participation : "table_id"
    candidacy |o..o{ ballot_selection : "candidacy_id"
    candidacy |o..o{ result_tally : "candidacy_id"
```

`participation` y `ballot` no tienen ninguna columna en común salvo la elección: es lo que impide
relacionar a un ciudadano con su voto (ADR 0008).

## Tablas por esquema

| Esquema | Tablas |
|---|---|
| `shared` | `idempotency_key`, historial de Flyway |
| `users` | `app_user` |
| `adminelectoral` | `election`, `polling_center`, `polling_table`, `voter_registration`, `party`, `candidacy`, `review_history` |
| `files` | `stored_file` |
| `voting` | `participation`, `ballot`, `ballot_selection`, `result_publication`, `result_tally` |
| `notifications` | `notification` |

## Restricciones

Mermaid no representa `CHECK`, índices parciales ni triggers; se listan aquí.

### `users.app_user`

| Restricción | Regla |
|---|---|
| `uq_app_user_username`, `uq_app_user_cui` | Un usuario y una cuenta por CUI |
| `ck_app_user_role` | Uno de los tres roles |
| `ck_app_user_cui_format` | CUI de 13 dígitos |
| `ck_app_user_citizen_has_cui` | Todo `CIUDADANO` tiene CUI |

### `adminelectoral`

| Tabla | Restricción | Regla |
|---|---|---|
| `election` | `uq_election_code` | Código único |
| `election` | `ck_election_status` | Uno de los cinco estados |
| `election` | `ck_election_deadlines_order` | Partidos < candidaturas < empadronamiento ≤ inicio < cierre |
| `election` | `ux_election_single_open` (índice parcial) | Solo una elección no `PUBLICADA` |
| `polling_center` | `uq_polling_center_code` | Código único por elección |
| `polling_center` | `ck_polling_center_dep`, `ck_polling_center_mun` | Códigos de 2 y 4 dígitos |
| `polling_table` | `uq_polling_table_code` | Código único por centro |
| `polling_table` | `ck_polling_table_capacity` | Capacidad mayor que cero |
| `polling_table` | `ck_polling_table_occupied` | `0 ≤ occupied ≤ capacity`: nunca se excede el cupo |
| `voter_registration` | `uq_voter_registration` | Un empadronamiento por ciudadano y elección |
| `voter_registration` | `ck_voter_registration_cui`, `ck_voter_registration_mun` | Formato de CUI y municipio |
| `party` | `uq_party_id_election` | Permite la FK compuesta desde `candidacy` |
| `party` | `ck_party_status`, `ck_party_phone`, `ck_party_rep_cui` | Estado, teléfono de 8 dígitos y CUI |
| `party` | `ck_party_name_not_blank`, `ck_party_acronym_not_blank` | Nombre y siglas no vacíos |
| `party` | `ux_party_active_name`, `ux_party_active_acronym` (parciales) | Únicos entre activos, sin distinguir mayúsculas ni espacios en los extremos |
| `party` | `ux_party_active_representative` (parcial) | Un partido activo por representante y elección |
| `candidacy` | `fk_candidacy_party` | El partido es de la misma elección |
| `candidacy` | `ck_candidacy_status`, `ck_candidacy_position`, `ck_candidacy_cui` | Estado, cargo y CUI |
| `candidacy` | `ck_candidacy_municipality` | Alcaldía con municipio; presidencia sin él |
| `candidacy` | `ck_candidacy_name_not_blank` | Nombre no vacío |
| `candidacy` | `ux_candidacy_active_citizen` (parcial) | Una candidatura activa por ciudadano y elección |
| `candidacy` | `ux_candidacy_active_president` (parcial) | Una presidencia activa por partido |
| `candidacy` | `ux_candidacy_active_mayor` (parcial) | Una alcaldía activa por partido y municipio |
| `review_history` | `ck_review_history_target` | Refiere a un partido o a una candidatura, no a ambos |
| `review_history` | `ck_review_history_status` | Estados válidos |
| `review_history` | `ck_review_history_reason` | `OBSERVADO` y `RECHAZADO` exigen motivo |

«Activo» significa que no está `RECHAZADO`.

### `files.stored_file`

| Restricción | Regla |
|---|---|
| `uq_stored_file_object` | Un registro por objeto del bucket |
| `ck_stored_file_visibility` | `PUBLIC` o `PRIVATE` |
| `ck_stored_file_type_size` | PNG o JPEG hasta 2 MB; PDF hasta 5 MB |

### `voting`

| Tabla | Restricción | Regla |
|---|---|---|
| `participation` | `uq_participation` | Una participación por ciudadano y elección |
| `participation` | `ck_participation_cui` | CUI de 13 dígitos |
| `ballot` | `ck_ballot_mun` | Municipio de 4 dígitos |
| `ballot_selection` | Clave primaria `(ballot_id, position)` | Exactamente una opción por cargo |
| `ballot_selection` | `ck_ballot_selection_position`, `ck_ballot_selection_blank` | Cargo válido; blanco si y solo si no hay candidatura |
| `participation`, `ballot`, `ballot_selection` | `trg_participation_immutable`, `trg_ballot_immutable`, `trg_ballot_selection_immutable` | Prohíben `UPDATE` y `DELETE` |
| `result_publication` | `ck_result_publication_status` | Estado de publicación válido |
| `result_tally` | `ck_result_tally_position` | `PRESIDENCIA` o `ALCALDIA` |
| `result_tally` | `ck_result_tally_scope` | Columnas de ámbito coherentes; alcaldía solo municipal |
| `result_tally` | `ck_result_tally_votes` | Votos no negativos |
| `result_tally` | `ux_result_tally_scope` | Un conteo por cargo, ámbito y candidatura |

### `shared` y `notifications`

| Tabla | Restricción | Regla |
|---|---|---|
| `idempotency_key` | `uq_idempotency` | Una clave por usuario, método y ruta |
| `notification` | `ck_notification_type`, `ck_notification_send_status` | Trámite y estado de envío válidos |
| `notification` | `ck_notification_attempts` | Intentos no negativos |

## Índices de consulta

| Índice | Uso |
|---|---|
| `ix_polling_center_municipality` | Centros de un municipio al asignar mesa |
| `ix_voter_registration_table`, `ix_voter_registration_municipality` | Ocupación y conteos del padrón |
| `ix_party_election_status`, `ix_candidacy_filters`, `ix_candidacy_party` | Listados filtrados |
| `ix_review_history_party`, `ix_review_history_candidacy` | Historial ordenado por fecha |
| `ix_participation_table`, `ix_ballot_municipality`, `ix_ballot_selection_candidacy` | Participación y escrutinio |
| `ix_notification_send_status` | Notificaciones por estado |
| `ix_idempotency_expires` | Limpieza de claves vencidas |
