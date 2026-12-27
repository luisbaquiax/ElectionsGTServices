package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.crear.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.readmodel.CentroConOcupacion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;

/** Centro recién creado, sin mesas. La capacidad es la suma de sus mesas. */
public record CrearCentroResult(
        String codigo,
        String nombre,
        String direccion,
        String departamento,
        String municipio,
        long mesas,
        long capacidad,
        long ocupados) {

    static CrearCentroResult desde(CentroConOcupacion datos) {
        Centro centro = datos.centro();
        return new CrearCentroResult(
                centro.codigo(),
                centro.nombre(),
                centro.direccion(),
                centro.departamento(),
                centro.municipio(),
                datos.mesas(),
                datos.capacidad(),
                datos.ocupados());
    }
}
