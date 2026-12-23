package com.luisbaquiax.electionsgt.modules.voting.usecases.emitirvoto.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.shared.Cui;

import java.util.List;

/** Voto sin validar: las reglas se aplican después de comprobar si el ciudadano ya votó. */
public record EmitirVotoCommand(String eleccion, Cui ciudadano, List<Opcion> opciones) {

    public record Opcion(Cargo cargo, Long candidaturaId, boolean votoEnBlanco) {

        @Override
        public String toString() {
            return "Opcion[oculta]";
        }
    }

    /** Este objeto reúne ciudadano y selecciones: nunca debe imprimirse. */
    @Override
    public String toString() {
        return "EmitirVotoCommand[oculto]";
    }
}
