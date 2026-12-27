package com.luisbaquiax.adminelectoralservice.modules.files.infrastructure.persistence.mappers;

import com.luisbaquiax.adminelectoralservice.modules.files.domain.models.Archivo;
import com.luisbaquiax.adminelectoralservice.modules.files.infrastructure.persistence.entities.ArchivoJpaEntity;

public final class ArchivoPersistenceMapper {

    private ArchivoPersistenceMapper() {
    }

    public static ArchivoJpaEntity aEntidad(Archivo archivo) {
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

    public static Archivo aDominio(ArchivoJpaEntity entidad) {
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
