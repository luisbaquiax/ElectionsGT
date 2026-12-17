package com.luisbaquiax.electionsgt.modules.files.infrastructure.persistence;

import com.luisbaquiax.electionsgt.modules.files.domain.models.Archivo;

final class ArchivoPersistenceMapper {

    private ArchivoPersistenceMapper() {
    }

    static ArchivoJpaEntity aEntidad(Archivo archivo) {
        return new ArchivoJpaEntity(
                archivo.id(),
                archivo.bucket(),
                archivo.clave(),
                archivo.nombreOriginal(),
                archivo.tipoContenido(),
                archivo.bytes(),
                archivo.visibilidad(),
                archivo.usuarioId(),
                archivo.creadoEn());
    }

    static Archivo aDominio(ArchivoJpaEntity entidad) {
        return new Archivo(
                entidad.getId(),
                entidad.getBucket(),
                entidad.getObjectKey(),
                entidad.getOriginalName(),
                entidad.getContentType(),
                entidad.getSizeBytes(),
                entidad.getVisibility(),
                entidad.getUploadedByUserId(),
                entidad.getCreatedAt());
    }
}
