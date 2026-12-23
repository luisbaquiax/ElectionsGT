package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.usecases.candidatura.descargardocumento.application;

import com.luisbaquiax.electionsgt.modules.files.application.api.ArchivoContenido;

public record DescargarDocumentoCandidaturaResult(
        String nombreOriginal,
        String tipoContenido,
        byte[] contenido) {

    static DescargarDocumentoCandidaturaResult desde(ArchivoContenido archivo) {
        return new DescargarDocumentoCandidaturaResult(
                archivo.nombreOriginal(),
                archivo.tipoContenido(),
                archivo.contenido());
    }
}
