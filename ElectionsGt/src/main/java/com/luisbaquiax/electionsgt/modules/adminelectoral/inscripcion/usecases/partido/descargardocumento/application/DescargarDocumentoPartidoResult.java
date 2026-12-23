package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.usecases.partido.descargardocumento.application;

import com.luisbaquiax.electionsgt.modules.files.application.api.ArchivoContenido;

public record DescargarDocumentoPartidoResult(
        String nombreOriginal,
        String tipoContenido,
        byte[] contenido) {

    static DescargarDocumentoPartidoResult desde(ArchivoContenido archivo) {
        return new DescargarDocumentoPartidoResult(
                archivo.nombreOriginal(),
                archivo.tipoContenido(),
                archivo.contenido());
    }
}
