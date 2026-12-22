-- Idempotencia de escrituras (cabecera Idempotency-Key). NO se usa en el voto.
CREATE TABLE shared.idempotency_key (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id         BIGINT       NOT NULL,                 -- quien envía la solicitud (sin FK: módulo users)
    idempotency_key VARCHAR(100) NOT NULL,
    http_method     VARCHAR(10)  NOT NULL,
    request_path    VARCHAR(300) NOT NULL,
    request_hash    CHAR(64)     NOT NULL,                 -- SHA-256 del cuerpo: misma clave con otro cuerpo => conflicto
    response_status INT,                                   -- NULL mientras la solicitud original sigue en proceso
    response_body   TEXT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    expires_at      TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uq_idempotency UNIQUE (user_id, idempotency_key, http_method, request_path)
);
CREATE INDEX ix_idempotency_expires ON shared.idempotency_key (expires_at);

-- Cuentas. El perfil "representante de partido" NO es un rol: se deriva de ser quien registró un partido activo.
CREATE TABLE users.app_user (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL,                   -- ciudadanos: su CUI; personal precargado: su usuario
    cui           CHAR(13),                                -- solo ciudadanos
    email         VARCHAR(254) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,                   -- BCrypt/Argon2, nunca texto plano
    role          VARCHAR(30)  NOT NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_app_user_username UNIQUE (username),
    CONSTRAINT uq_app_user_cui UNIQUE (cui),               -- cada CUI puede tener una sola cuenta
    CONSTRAINT ck_app_user_role CHECK (role IN ('ADMINISTRADOR_ELECTORAL', 'REVISOR_ELECTORAL', 'CIUDADANO')),
    CONSTRAINT ck_app_user_cui_format CHECK (cui IS NULL OR cui ~ '^[0-9]{13}$'),
    CONSTRAINT ck_app_user_citizen_has_cui CHECK (role <> 'CIUDADANO' OR cui IS NOT NULL)
);

CREATE TABLE adminelectoral.election (
    id                              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code                            VARCHAR(30)  NOT NULL,
    name                            VARCHAR(150) NOT NULL,
    party_registration_deadline     TIMESTAMPTZ  NOT NULL,
    candidacy_registration_deadline TIMESTAMPTZ  NOT NULL,
    voter_registration_deadline     TIMESTAMPTZ  NOT NULL,
    voting_start                    TIMESTAMPTZ  NOT NULL,   -- fecha de referencia para la mayoría de edad
    voting_end                      TIMESTAMPTZ  NOT NULL,
    status                          VARCHAR(15)  NOT NULL DEFAULT 'CONFIGURACION',
    version                         BIGINT       NOT NULL DEFAULT 0,   -- bloqueo optimista
    created_at                      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at                      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_election_code UNIQUE (code),
    CONSTRAINT ck_election_status CHECK (status IN ('CONFIGURACION', 'PROGRAMADA', 'ABIERTA', 'CERRADA', 'PUBLICADA')),
    CONSTRAINT ck_election_deadlines_order CHECK (
        party_registration_deadline < candidacy_registration_deadline
        AND candidacy_registration_deadline < voter_registration_deadline
        AND voter_registration_deadline <= voting_start
        AND voting_start < voting_end
    )
);

-- Solo puede existir una elección que no esté PUBLICADA.
CREATE UNIQUE INDEX ux_election_single_open ON adminelectoral.election ((TRUE)) WHERE status <> 'PUBLICADA';

-- Centros y mesas
CREATE TABLE adminelectoral.polling_center (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    election_id     BIGINT       NOT NULL,                  -- elección del módulo adminelectoral
    code            VARCHAR(30)  NOT NULL,
    name            VARCHAR(150) NOT NULL,
    address         VARCHAR(250) NOT NULL,
    department_code CHAR(2)      NOT NULL,                  -- catálogo RENAP
    municipality_code CHAR(4)    NOT NULL,                  -- catálogo RENAP; se valida que pertenezca al departamento
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_polling_center_code UNIQUE (election_id, code),
    CONSTRAINT ck_polling_center_dep CHECK (department_code ~ '^[0-9]{2}$'),
    CONSTRAINT ck_polling_center_mun CHECK (municipality_code ~ '^[0-9]{4}$')
);
CREATE INDEX ix_polling_center_municipality ON adminelectoral.polling_center (election_id, municipality_code);

CREATE TABLE adminelectoral.polling_table (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    center_id  BIGINT      NOT NULL REFERENCES adminelectoral.polling_center (id) ON DELETE CASCADE,
    code       VARCHAR(30) NOT NULL,
    capacity   INT         NOT NULL,
    occupied   INT         NOT NULL DEFAULT 0,
    CONSTRAINT uq_polling_table_code UNIQUE (center_id, code),
    CONSTRAINT ck_polling_table_capacity CHECK (capacity > 0),
    -- Última barrera ante concurrencia: la base de datos nunca permite exceder la capacidad.
    CONSTRAINT ck_polling_table_occupied CHECK (occupied >= 0 AND occupied <= capacity)
);
-- Ocupar un lugar: UPDATE ... SET occupied = occupied + 1 WHERE id = ? AND occupied < capacity (0 filas = sin cupo).

-- Padrón
CREATE TABLE adminelectoral.voter_registration (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    election_id       BIGINT      NOT NULL,
    citizen_cui       CHAR(13)    NOT NULL,
    table_id          BIGINT      NOT NULL REFERENCES adminelectoral.polling_table (id),
    municipality_code CHAR(4)     NOT NULL,                 -- municipio de residencia verificado en RENAP
    enabled           BOOLEAN     NOT NULL,                 -- habilitación verificada en RENAP
    verified_at       TIMESTAMPTZ NOT NULL,
    registered_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_voter_registration UNIQUE (election_id, citizen_cui),   -- un empadronamiento por elección
    CONSTRAINT ck_voter_registration_cui CHECK (citizen_cui ~ '^[0-9]{13}$'),
    CONSTRAINT ck_voter_registration_mun CHECK (municipality_code ~ '^[0-9]{4}$')
);
CREATE INDEX ix_voter_registration_table ON adminelectoral.voter_registration (table_id);
CREATE INDEX ix_voter_registration_municipality ON adminelectoral.voter_registration (election_id, municipality_code);

-- Partidos
CREATE TABLE adminelectoral.party (
    id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    election_id           BIGINT       NOT NULL,
    name                  VARCHAR(100) NOT NULL,
    acronym               VARCHAR(10)  NOT NULL,
    phone                 CHAR(8)      NOT NULL,
    representative_cui    CHAR(13)     NOT NULL,
    logo_file_id          BIGINT       NOT NULL,            -- módulo files (sin FK)
    documentation_file_id BIGINT       NOT NULL,
    status                VARCHAR(12)  NOT NULL DEFAULT 'PENDIENTE',
    version               BIGINT       NOT NULL DEFAULT 0,
    created_at            TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at            TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_party_id_election UNIQUE (id, election_id),   -- permite la FK compuesta de candidatura
    CONSTRAINT ck_party_status CHECK (status IN ('PENDIENTE', 'OBSERVADO', 'RECHAZADO', 'APROBADO')),
    CONSTRAINT ck_party_phone CHECK (phone ~ '^[0-9]{8}$'),
    CONSTRAINT ck_party_rep_cui CHECK (representative_cui ~ '^[0-9]{13}$'),
    CONSTRAINT ck_party_name_not_blank CHECK (btrim(name) <> ''),
    CONSTRAINT ck_party_acronym_not_blank CHECK (btrim(acronym) <> '')
);
-- "Activo" = no RECHAZADO. Unicidad sin distinguir mayúsculas ni espacios al inicio o final.
CREATE UNIQUE INDEX ux_party_active_name    ON adminelectoral.party (election_id, lower(btrim(name)))    WHERE status <> 'RECHAZADO';
CREATE UNIQUE INDEX ux_party_active_acronym ON adminelectoral.party (election_id, lower(btrim(acronym))) WHERE status <> 'RECHAZADO';
CREATE UNIQUE INDEX ux_party_active_representative ON adminelectoral.party (election_id, representative_cui) WHERE status <> 'RECHAZADO';
CREATE INDEX ix_party_election_status ON adminelectoral.party (election_id, status);

-- Candidaturas
CREATE TABLE adminelectoral.candidacy (
    id                     BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    election_id            BIGINT      NOT NULL,
    party_id               BIGINT      NOT NULL,
    citizen_cui            CHAR(13)    NOT NULL,
    candidate_name         VARCHAR(200) NOT NULL,          -- tomado de RENAP al inscribir o corregir
    position               VARCHAR(12) NOT NULL,
    municipality_code      CHAR(4),                          -- solo ALCALDIA
    photo_file_id          BIGINT      NOT NULL,
    legal_document_file_id BIGINT      NOT NULL,
    status                 VARCHAR(12) NOT NULL DEFAULT 'PENDIENTE',
    version                BIGINT      NOT NULL DEFAULT 0,
    created_at             TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at             TIMESTAMPTZ NOT NULL DEFAULT now(),
    -- El partido pertenece a la misma elección que la candidatura.
    CONSTRAINT fk_candidacy_party FOREIGN KEY (party_id, election_id)
        REFERENCES adminelectoral.party (id, election_id),
    CONSTRAINT ck_candidacy_status CHECK (status IN ('PENDIENTE', 'OBSERVADO', 'RECHAZADO', 'APROBADO')),
    CONSTRAINT ck_candidacy_position CHECK (position IN ('PRESIDENCIA', 'ALCALDIA')),
    CONSTRAINT ck_candidacy_municipality CHECK (
        (position = 'ALCALDIA'    AND municipality_code IS NOT NULL AND municipality_code ~ '^[0-9]{4}$')
        OR (position = 'PRESIDENCIA' AND municipality_code IS NULL)
    ),
    CONSTRAINT ck_candidacy_cui CHECK (citizen_cui ~ '^[0-9]{13}$'),
    CONSTRAINT ck_candidacy_name_not_blank CHECK (btrim(candidate_name) <> '')
);
-- Reglas de unicidad sobre candidaturas activas (no RECHAZADAS).
CREATE UNIQUE INDEX ux_candidacy_active_citizen ON adminelectoral.candidacy (election_id, citizen_cui) WHERE status <> 'RECHAZADO';
CREATE UNIQUE INDEX ux_candidacy_active_president ON adminelectoral.candidacy (election_id, party_id)
    WHERE position = 'PRESIDENCIA' AND status <> 'RECHAZADO';
CREATE UNIQUE INDEX ux_candidacy_active_mayor ON adminelectoral.candidacy (election_id, party_id, municipality_code)
    WHERE position = 'ALCALDIA' AND status <> 'RECHAZADO';
CREATE INDEX ix_candidacy_filters ON adminelectoral.candidacy (election_id, status, position, municipality_code);
CREATE INDEX ix_candidacy_party ON adminelectoral.candidacy (party_id);

-- Historial de revisiones (mismo mecanismo para partidos y candidaturas)
CREATE TABLE adminelectoral.review_history (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    party_id        BIGINT      REFERENCES adminelectoral.party (id),
    candidacy_id    BIGINT      REFERENCES adminelectoral.candidacy (id),
    previous_status VARCHAR(12),                              -- NULL en la solicitud nueva
    new_status      VARCHAR(12) NOT NULL,
    reason          VARCHAR(500),
    actor_user_id   BIGINT      NOT NULL,                     -- módulo users (sin FK)
    acted_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_review_history_target CHECK ((party_id IS NOT NULL)::int + (candidacy_id IS NOT NULL)::int = 1),
    CONSTRAINT ck_review_history_status CHECK (
        new_status IN ('PENDIENTE', 'OBSERVADO', 'RECHAZADO', 'APROBADO')
        AND (previous_status IS NULL OR previous_status IN ('PENDIENTE', 'OBSERVADO', 'RECHAZADO', 'APROBADO'))
    ),
    CONSTRAINT ck_review_history_reason CHECK (new_status NOT IN ('OBSERVADO', 'RECHAZADO') OR btrim(coalesce(reason, '')) <> '')
);
CREATE INDEX ix_review_history_party ON adminelectoral.review_history (party_id, acted_at);
CREATE INDEX ix_review_history_candidacy ON adminelectoral.review_history (candidacy_id, acted_at);
-- Solo referencias y metadatos; el contenido vive en el servicio externo de almacenamiento.
CREATE TABLE files.stored_file (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    bucket           VARCHAR(63)  NOT NULL,
    object_key       VARCHAR(255) NOT NULL,
    original_name    VARCHAR(255) NOT NULL,
    content_type     VARCHAR(100) NOT NULL,
    size_bytes       BIGINT       NOT NULL,
    visibility       VARCHAR(10)  NOT NULL DEFAULT 'PRIVATE',
    uploaded_by_user_id BIGINT    NOT NULL,                   -- módulo users (sin FK)
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_stored_file_object UNIQUE (bucket, object_key),
    CONSTRAINT ck_stored_file_visibility CHECK (visibility IN ('PUBLIC', 'PRIVATE')),
    -- Imágenes PNG/JPEG hasta 2 MB; PDF hasta 5 MB.
    CONSTRAINT ck_stored_file_type_size CHECK (
        (content_type IN ('image/png', 'image/jpeg') AND size_bytes > 0 AND size_bytes <= 2097152)
        OR (content_type = 'application/pdf' AND size_bytes > 0 AND size_bytes <= 5242880)
    )
);
-- Participación (QUIÉN votó)
CREATE TABLE voting.participation (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    election_id BIGINT      NOT NULL,
    citizen_cui CHAR(13)    NOT NULL,
    table_id    BIGINT      NOT NULL,                        -- módulo adminelectoral (sin FK)
    voted_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_participation UNIQUE (election_id, citizen_cui),   -- una sola participación por ciudadano y elección
    CONSTRAINT ck_participation_cui CHECK (citizen_cui ~ '^[0-9]{13}$')
);
CREATE INDEX ix_participation_table ON voting.participation (election_id, table_id);

-- Papeleta (QUÉ se votó)
-- Sin ciudadano, sin mesa y sin marca de tiempo: nada permite relacionarla con una participación.
CREATE TABLE voting.ballot (
    id                UUID    PRIMARY KEY DEFAULT gen_random_uuid(),
    election_id       BIGINT  NOT NULL,
    municipality_code CHAR(4) NOT NULL,
    CONSTRAINT ck_ballot_mun CHECK (municipality_code ~ '^[0-9]{4}$')
);
CREATE INDEX ix_ballot_municipality ON voting.ballot (election_id, municipality_code);

CREATE TABLE voting.ballot_selection (
    ballot_id    UUID        NOT NULL REFERENCES voting.ballot (id),
    position     VARCHAR(12) NOT NULL,
    candidacy_id BIGINT,                                    -- módulo adminelectoral (sin FK); NULL = voto en blanco
    is_blank     BOOLEAN     NOT NULL,
    PRIMARY KEY (ballot_id, position),                      -- exactamente una opción por cargo
    CONSTRAINT ck_ballot_selection_position CHECK (position IN ('PRESIDENCIA', 'ALCALDIA')),
    CONSTRAINT ck_ballot_selection_blank CHECK (is_blank = (candidacy_id IS NULL))
);
CREATE INDEX ix_ballot_selection_candidacy ON voting.ballot_selection (candidacy_id);

-- Una papeleta aceptada no puede editarse ni eliminarse (TRUNCATE no dispara estos triggers: útil para limpiar pruebas).
CREATE FUNCTION voting.forbid_mutation() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'Los registros de % son inmutables (%).', TG_TABLE_NAME, TG_OP USING ERRCODE = 'restrict_violation';
END;
$$;
CREATE TRIGGER trg_participation_immutable      BEFORE UPDATE OR DELETE ON voting.participation      FOR EACH ROW EXECUTE FUNCTION voting.forbid_mutation();
CREATE TRIGGER trg_ballot_immutable             BEFORE UPDATE OR DELETE ON voting.ballot             FOR EACH ROW EXECUTE FUNCTION voting.forbid_mutation();
CREATE TRIGGER trg_ballot_selection_immutable   BEFORE UPDATE OR DELETE ON voting.ballot_selection  FOR EACH ROW EXECUTE FUNCTION voting.forbid_mutation();

-- Escrutinio y publicación
CREATE TABLE voting.result_publication (
    election_id               BIGINT PRIMARY KEY,
    status                    VARCHAR(15) NOT NULL DEFAULT 'SIN_PUBLICAR',
    tallied_at                TIMESTAMPTZ NOT NULL,
    preliminary_published_at  TIMESTAMPTZ,
    definitive_published_at   TIMESTAMPTZ,
    CONSTRAINT ck_result_publication_status CHECK (status IN ('SIN_PUBLICAR', 'PRELIMINAR', 'DEFINITIVO'))
);

-- Votos consolidados por cargo, ámbito y candidatura (candidacy_id NULL = voto en blanco).
-- Los porcentajes (2 decimales) se calculan al consultar sobre el total del ámbito, incluidos los blancos.
CREATE TABLE voting.result_tally (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    election_id       BIGINT      NOT NULL REFERENCES voting.result_publication (election_id),
    position          VARCHAR(12) NOT NULL,
    scope_level       VARCHAR(15) NOT NULL,
    department_code   CHAR(2),
    municipality_code CHAR(4),
    candidacy_id      BIGINT,
    votes             BIGINT      NOT NULL,
    CONSTRAINT ck_result_tally_position CHECK (position IN ('PRESIDENCIA', 'ALCALDIA')),
    CONSTRAINT ck_result_tally_scope CHECK (
        (scope_level = 'NACIONAL'     AND department_code IS NULL     AND municipality_code IS NULL     AND position = 'PRESIDENCIA')
        OR (scope_level = 'DEPARTAMENTAL' AND department_code IS NOT NULL AND municipality_code IS NULL AND position = 'PRESIDENCIA')
        OR (scope_level = 'MUNICIPAL'     AND department_code IS NOT NULL AND municipality_code IS NOT NULL)
    ),
    CONSTRAINT ck_result_tally_votes CHECK (votes >= 0)
);
CREATE UNIQUE INDEX ux_result_tally_scope ON voting.result_tally
    (election_id, position, scope_level, COALESCE(department_code, ''), COALESCE(municipality_code, ''), COALESCE(candidacy_id, 0));
CREATE TABLE notifications.notification (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    recipient_email VARCHAR(254) NOT NULL,
    procedure_type  VARCHAR(30)  NOT NULL,
    reference_id    BIGINT       NOT NULL,                    -- id de la cuenta, partido, candidatura o empadronamiento
    procedure_status VARCHAR(20) NOT NULL,                    -- estado informado (PENDIENTE, APROBADO, OBSERVADO, RECHAZADO, REGISTRADO)
    reason          VARCHAR(500),
    subject         VARCHAR(150) NOT NULL,                    -- el HTML no se guarda: se genera en cada envío
    data            JSONB        NOT NULL,                    -- datos de la plantilla; nunca selecciones de voto
    send_status     VARCHAR(10)  NOT NULL DEFAULT 'PENDIENTE',
    attempts        INT          NOT NULL DEFAULT 0,
    last_error      VARCHAR(500),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    sent_at         TIMESTAMPTZ,
    CONSTRAINT ck_notification_type CHECK (procedure_type IN
        ('CUENTA', 'PARTIDO', 'CANDIDATURA', 'EMPADRONAMIENTO')),
    CONSTRAINT ck_notification_send_status CHECK (send_status IN ('PENDIENTE', 'ENVIADA', 'FALLIDA')),
    CONSTRAINT ck_notification_attempts CHECK (attempts >= 0)
);
CREATE INDEX ix_notification_send_status ON notifications.notification (send_status);
