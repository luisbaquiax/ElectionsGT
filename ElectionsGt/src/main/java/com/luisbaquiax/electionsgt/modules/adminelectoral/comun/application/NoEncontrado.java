package com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application;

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

    public static NotFoundException empadronamiento() {
        return new NotFoundException(
                "empadronamiento-no-encontrado",
                "No está empadronado en la elección.");
    }

    public static NotFoundException partido() {
        return new NotFoundException("partido-no-encontrado", "El partido no existe.");
    }

    public static NotFoundException candidatura() {
        return new NotFoundException("candidatura-no-encontrada", "La candidatura no existe.");
    }
}
