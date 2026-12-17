package com.luisbaquiax.electionsgt.modules.voting.infrastructure.http.voto;

import java.time.OffsetDateTime;

/** No incluye el id de la papeleta ni las selecciones. */
record VotoResponse(String eleccion, OffsetDateTime aceptadoEn) {
}
