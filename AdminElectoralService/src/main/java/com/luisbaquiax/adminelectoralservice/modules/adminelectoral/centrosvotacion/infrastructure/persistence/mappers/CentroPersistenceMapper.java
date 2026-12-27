package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.mappers;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Territorio;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.readmodel.CentroConOcupacion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.entities.CentroJpaEntity;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.infrastructure.persistence.repositories.CentroOcupacionFila;

public final class CentroPersistenceMapper {

    private CentroPersistenceMapper() {
    }

    public static CentroJpaEntity aEntidad(Centro centro) {
        return new CentroJpaEntity(
                centro.id(),
                centro.eleccionId(),
                centro.codigo(),
                centro.nombre(),
                centro.direccion(),
                centro.departamento(),
                centro.territorio().nombreDepartamento(),
                centro.municipio(),
                centro.territorio().nombreMunicipio(),
                centro.creadoEn());
    }

    public static Centro aDominio(CentroJpaEntity entidad) {
        return new Centro(
                entidad.getId(),
                entidad.getElectionId(),
                entidad.getCode(),
                entidad.getName(),
                entidad.getAddress(),
                new Territorio(
                        entidad.getDepartmentCode(),
                        entidad.getDepartmentName(),
                        entidad.getMunicipalityCode(),
                        entidad.getMunicipalityName()),
                entidad.getCreatedAt());
    }

    public static CentroConOcupacion aDominio(CentroOcupacionFila fila) {
        return new CentroConOcupacion(
                aDominio(fila.centro()),
                fila.mesas(),
                fila.capacidad(),
                fila.ocupados());
    }
}
