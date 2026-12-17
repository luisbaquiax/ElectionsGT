package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.http.eleccion;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EstadoEleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Calendario;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Eleccion;
import com.luisbaquiax.electionsgt.modules.shared.HoraGuatemala;

import java.time.OffsetDateTime;

record EleccionResponse(
        String codigo,
        String nombre,
        EstadoEleccion estado,
        CalendarioResponse calendario,
        long version) {

    static EleccionResponse desde(Eleccion eleccion) {
        Calendario calendario = eleccion.calendario();
        return new EleccionResponse(
                eleccion.codigo(),
                eleccion.nombre(),
                eleccion.estado(),
                new CalendarioResponse(
                        HoraGuatemala.desde(calendario.limitePartidos()),
                        HoraGuatemala.desde(calendario.limiteCandidaturas()),
                        HoraGuatemala.desde(calendario.limiteEmpadronamiento()),
                        HoraGuatemala.desde(calendario.inicioJornada()),
                        HoraGuatemala.desde(calendario.cierreJornada())),
                eleccion.version());
    }

    record CalendarioResponse(
            OffsetDateTime limitePartidos,
            OffsetDateTime limiteCandidaturas,
            OffsetDateTime limiteEmpadronamiento,
            OffsetDateTime inicioJornada,
            OffsetDateTime cierreJornada) {
    }
}
