package com.luisbaquiax.electionsgt.modules.files.domain.models;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.BusinessRuleException;

import java.time.Instant;

/** Metadatos de un archivo. El id es nulo hasta guardarlos. */
public record Archivo(
        Long id,
        String bucket,
        String clave,
        String nombreOriginal,
        String tipoContenido,
        long bytes,
        Visibilidad visibilidad,
        long usuarioId,
        Instant creadoEn) {

    public boolean esPublico() {
        return visibilidad == Visibilidad.PUBLIC;
    }

    /** Solo las imágenes pueden ser públicas. */
    public Archivo publicar() {
        if (!tipoContenido.startsWith("image/"))
            throw new BusinessRuleException(
                    "archivo-no-publicable",
                    "Los documentos no se pueden publicar.");
        return new Archivo(
                id,
                bucket,
                clave,
                nombreOriginal,
                tipoContenido,
                bytes,
                Visibilidad.PUBLIC,
                usuarioId,
                creadoEn);
    }
}
