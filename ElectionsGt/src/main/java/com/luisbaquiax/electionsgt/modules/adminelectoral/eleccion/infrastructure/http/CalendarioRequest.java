package com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.infrastructure.http;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.OptBoolean;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.Calendario;
import com.luisbaquiax.electionsgt.modules.shared.HoraGuatemala;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/** Fechas en hora de Guatemala, sin desfase. Con {@code Z} u otro desfase responde 400. */
record CalendarioRequest(
        @NotNull(message = "El límite de partidos es obligatorio.")
        @JsonFormat(lenient = OptBoolean.FALSE)
        LocalDateTime limitePartidos,

        @NotNull(message = "El límite de candidaturas es obligatorio.")
        @JsonFormat(lenient = OptBoolean.FALSE)
        LocalDateTime limiteCandidaturas,

        @NotNull(message = "El límite de empadronamiento es obligatorio.")
        @JsonFormat(lenient = OptBoolean.FALSE)
        LocalDateTime limiteEmpadronamiento,

        @NotNull(message = "El inicio de la jornada es obligatorio.")
        @JsonFormat(lenient = OptBoolean.FALSE)
        LocalDateTime inicioJornada,

        @NotNull(message = "El cierre de la jornada es obligatorio.")
        @JsonFormat(lenient = OptBoolean.FALSE)
        LocalDateTime cierreJornada) {

    Calendario aDominio() {
        return new Calendario(
                HoraGuatemala.aInstante(limitePartidos),
                HoraGuatemala.aInstante(limiteCandidaturas),
                HoraGuatemala.aInstante(limiteEmpadronamiento),
                HoraGuatemala.aInstante(inicioJornada),
                HoraGuatemala.aInstante(cierreJornada));
    }
}
