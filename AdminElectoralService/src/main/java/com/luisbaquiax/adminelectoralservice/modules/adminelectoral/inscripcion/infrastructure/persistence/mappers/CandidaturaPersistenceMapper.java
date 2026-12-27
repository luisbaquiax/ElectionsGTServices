package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.mappers;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Candidatura;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.infrastructure.persistence.entities.CandidaturaJpaEntity;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;

public final class CandidaturaPersistenceMapper {

    private CandidaturaPersistenceMapper() {
    }

    public static CandidaturaJpaEntity aEntidad(Candidatura candidatura) {
        return new CandidaturaJpaEntity(
                candidatura.id(),
                candidatura.eleccionId(),
                candidatura.partidoId(),
                candidatura.ciudadano().valor(),
                candidatura.nombre(),
                candidatura.cargo(),
                candidatura.municipio(),
                candidatura.fotografiaId(),
                candidatura.documentoId(),
                candidatura.estado(),
                candidatura.version(),
                candidatura.creadaEn(),
                candidatura.actualizadaEn());
    }

    public static Candidatura aDominio(CandidaturaJpaEntity entidad) {
        return new Candidatura(
                entidad.getId(),
                entidad.getElectionId(),
                entidad.getPartyId(),
                new Cui(entidad.getCitizenCui()),
                entidad.getCandidateName(),
                entidad.getPosition(),
                entidad.getMunicipalityCode(),
                entidad.getPhotoFileId(),
                entidad.getLegalDocumentFileId(),
                entidad.getStatus(),
                entidad.getVersion(),
                entidad.getCreatedAt(),
                entidad.getUpdatedAt());
    }
}
