package com.luisbaquiax.electionsgt.modules.files.usecases.guardar.application;

import com.luisbaquiax.electionsgt.modules.files.application.api.UsoArchivo;

/** @param usuarioId cuenta que lo sube */
public record GuardarArchivoCommand(
        UsoArchivo uso,
        String nombreOriginal,
        byte[] contenido,
        long usuarioId) {
}
