package com.luisbaquiax.electionsgt.modules.files.application.api;

/**
 * Archivo por guardar.
 *
 * @param usuarioId cuenta que lo sube
 */
public record NuevoArchivo(
        UsoArchivo uso,
        String nombreOriginal,
        byte[] contenido,
        long usuarioId) {
}
