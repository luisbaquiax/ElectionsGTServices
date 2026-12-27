package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.mappers;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.entities.PartidoJpaEntity;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;

public final class PartidoPersistenceMapper {

    private PartidoPersistenceMapper() {
    }

    public static PartidoJpaEntity aEntidad(Partido partido) {
        return new PartidoJpaEntity(
                partido.id(),
                partido.eleccionId(),
                partido.nombre(),
                partido.siglas(),
                partido.telefono(),
                partido.representante().valor(),
                partido.logotipoId(),
                partido.documentacionId(),
                partido.estado(),
                partido.version(),
                partido.creadoEn(),
                partido.actualizadoEn());
    }

    public static Partido aDominio(PartidoJpaEntity entidad) {
        return new Partido(
                entidad.getId(),
                entidad.getElectionId(),
                entidad.getName(),
                entidad.getAcronym(),
                entidad.getPhone(),
                new Cui(entidad.getRepresentativeCui()),
                entidad.getLogoFileId(),
                entidad.getDocumentationFileId(),
                entidad.getStatus(),
                entidad.getVersion(),
                entidad.getCreatedAt(),
                entidad.getUpdatedAt());
    }
}
