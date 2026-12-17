package com.luisbaquiax.electionsgt.modules.voting.infrastructure.http.resultados;

import com.luisbaquiax.electionsgt.modules.shared.HoraGuatemala;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Publicacion;

import java.time.Instant;
import java.time.OffsetDateTime;

record PublicacionResponse(String eleccion, EstadoPublicacion estado, OffsetDateTime publicadoEn) {

    static PublicacionResponse desde(String eleccion, Publicacion publicacion) {
        Instant fecha = publicacion.estado() == EstadoPublicacion.DEFINITIVO
                ? publicacion.definitivaEn()
                : publicacion.preliminarEn();
        return new PublicacionResponse(
                eleccion,
                publicacion.estado(),
                HoraGuatemala.desde(fecha));
    }
}
