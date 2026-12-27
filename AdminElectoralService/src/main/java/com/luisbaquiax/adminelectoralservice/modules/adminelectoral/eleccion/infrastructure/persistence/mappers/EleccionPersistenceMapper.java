package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.infrastructure.persistence.mappers;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Calendario;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.infrastructure.persistence.entities.EleccionJpaEntity;

public final class EleccionPersistenceMapper {

    private EleccionPersistenceMapper() {
    }

    public static EleccionJpaEntity aEntidad(Eleccion eleccion) {
        Calendario calendario = eleccion.calendario();
        return new EleccionJpaEntity(
                eleccion.id(),
                eleccion.codigo(),
                eleccion.nombre(),
                calendario.limitePartidos(),
                calendario.limiteCandidaturas(),
                calendario.limiteEmpadronamiento(),
                calendario.inicioJornada(),
                calendario.cierreJornada(),
                eleccion.estado(),
                eleccion.version(),
                eleccion.creadaEn(),
                eleccion.actualizadaEn());
    }

    public static Eleccion aDominio(EleccionJpaEntity entidad) {
        return new Eleccion(
                entidad.getId(),
                entidad.getCode(),
                entidad.getName(),
                new Calendario(
                        entidad.getPartyRegistrationDeadline(),
                        entidad.getCandidacyRegistrationDeadline(),
                        entidad.getVoterRegistrationDeadline(),
                        entidad.getVotingStart(),
                        entidad.getVotingEnd()),
                entidad.getStatus(),
                entidad.getVersion(),
                entidad.getCreatedAt(),
                entidad.getUpdatedAt());
    }
}
