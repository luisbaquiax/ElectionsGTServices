package com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.mappers;

import com.luisbaquiax.padronservice.modules.padron.domain.models.EleccionReferencia;
import com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.entities.EleccionJpaEntity;

public final class EleccionPersistenceMapper {

    private EleccionPersistenceMapper() {
    }

    public static EleccionJpaEntity aEntidad(EleccionReferencia eleccion) {
        return new EleccionJpaEntity(
                eleccion.id(),
                eleccion.codigo(),
                eleccion.nombre(),
                eleccion.limiteEmpadronamiento(),
                eleccion.inicioJornada());
    }

    public static EleccionReferencia aDominio(EleccionJpaEntity entidad) {
        return new EleccionReferencia(
                entidad.getId(),
                entidad.getCode(),
                entidad.getName(),
                entidad.getVoterRegistrationDeadline(),
                entidad.getVotingStart());
    }
}
