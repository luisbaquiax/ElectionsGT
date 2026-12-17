package com.luisbaquiax.electionsgt.modules.adminelectoral.application;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.NotFoundException;

/** Errores 404 comunes a los casos de uso del módulo. */
public final class NoEncontrado {

    private NoEncontrado() {
    }

    public static NotFoundException eleccion() {
        return new NotFoundException("eleccion-no-encontrada", "La elección no existe.");
    }

    public static NotFoundException centro() {
        return new NotFoundException("centro-no-encontrado", "El centro no existe en la elección.");
    }

    public static NotFoundException mesa() {
        return new NotFoundException("mesa-no-encontrada", "La mesa no existe en el centro.");
    }
}
