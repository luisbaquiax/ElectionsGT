package com.luisbaquiax.electionsgt.modules.files.application.api;

public record ArchivoContenido(
        long id,
        String nombreOriginal,
        String tipoContenido,
        byte[] contenido) {
}
