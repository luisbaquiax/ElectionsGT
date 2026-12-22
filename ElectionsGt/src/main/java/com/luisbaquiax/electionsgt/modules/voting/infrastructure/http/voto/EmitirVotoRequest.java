package com.luisbaquiax.electionsgt.modules.voting.infrastructure.http.voto;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.voting.application.usecase.voto.VotoCommand;

import java.util.List;
import java.util.Objects;

/**
 * Una selección por cargo. No usa Bean Validation: el caso de uso comprueba antes si el
 * ciudadano ya votó, para que todo reintento responda lo mismo.
 */
record EmitirVotoRequest(List<SeleccionRequest> selecciones) {

    /** Se envía {@code candidaturaId} o {@code votoEnBlanco: true}, no ambos. */
    record SeleccionRequest(Cargo cargo, Long candidaturaId, Boolean votoEnBlanco) {

        @Override
        public String toString() {
            return "SeleccionRequest[oculta]";
        }
    }

    VotoCommand aComando(String eleccion, Cui ciudadano) {
        List<SeleccionRequest> enviadas = selecciones == null ? List.of() : selecciones;
        return new VotoCommand(
                eleccion,
                ciudadano,
                enviadas.stream()
                        .filter(Objects::nonNull)
                        .map(seleccion -> new VotoCommand.Opcion(
                                seleccion.cargo(),
                                seleccion.candidaturaId(),
                                Boolean.TRUE.equals(seleccion.votoEnBlanco())))
                        .toList());
    }

    /** Spring escribe el cuerpo en el log con nivel DEBUG. */
    @Override
    public String toString() {
        return "EmitirVotoRequest[oculto]";
    }
}
