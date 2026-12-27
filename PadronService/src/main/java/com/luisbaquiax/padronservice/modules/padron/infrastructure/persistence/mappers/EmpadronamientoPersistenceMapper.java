package com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.mappers;

import com.luisbaquiax.padronservice.modules.padron.domain.models.Empadronamiento;
import com.luisbaquiax.padronservice.modules.padron.domain.models.MesaReservada;
import com.luisbaquiax.padronservice.modules.padron.infrastructure.persistence.entities.EmpadronamientoJpaEntity;
import com.luisbaquiax.padronservice.modules.shared.Cui;

public final class EmpadronamientoPersistenceMapper {

    private EmpadronamientoPersistenceMapper() {
    }

    public static EmpadronamientoJpaEntity aEntidad(Empadronamiento empadronamiento) {
        MesaReservada mesa = empadronamiento.mesa();
        return new EmpadronamientoJpaEntity(
                empadronamiento.id(),
                empadronamiento.sagaId(),
                empadronamiento.eleccionId(),
                empadronamiento.ciudadano().valor(),
                mesa.mesaId(),
                mesa.mesa(),
                mesa.centro(),
                mesa.nombreCentro(),
                mesa.direccion(),
                empadronamiento.departamento(),
                empadronamiento.municipio(),
                empadronamiento.habilitado(),
                empadronamiento.verificadoEn(),
                empadronamiento.registradoEn());
    }

    public static Empadronamiento aDominio(EmpadronamientoJpaEntity entidad) {
        return new Empadronamiento(
                entidad.getId(),
                entidad.getSagaId(),
                entidad.getElectionId(),
                new Cui(entidad.getCitizenCui()),
                new MesaReservada(
                        entidad.getTableId(),
                        entidad.getTableCode(),
                        entidad.getCenterCode(),
                        entidad.getCenterName(),
                        entidad.getCenterAddress()),
                entidad.getDepartmentCode(),
                entidad.getMunicipalityCode(),
                entidad.isEnabled(),
                entidad.getVerifiedAt(),
                entidad.getRegisteredAt());
    }
}
