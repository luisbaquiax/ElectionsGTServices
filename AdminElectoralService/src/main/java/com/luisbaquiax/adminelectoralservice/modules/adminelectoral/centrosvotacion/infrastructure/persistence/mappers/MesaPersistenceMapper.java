package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.mappers;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Mesa;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.entities.MesaJpaEntity;

public final class MesaPersistenceMapper {

    private MesaPersistenceMapper() {
    }

    public static MesaJpaEntity aEntidad(Mesa mesa) {
        return new MesaJpaEntity(
                mesa.id(),
                mesa.centroId(),
                mesa.codigo(),
                mesa.capacidad(),
                mesa.ocupados());
    }

    public static Mesa aDominio(MesaJpaEntity entidad) {
        return new Mesa(
                entidad.getId(),
                entidad.getCenterId(),
                entidad.getCode(),
                entidad.getCapacity(),
                entidad.getOccupied());
    }
}
