package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.modificar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.readmodel.CentroConOcupacion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;

/** Centro modificado, con su ocupación. La capacidad es la suma de sus mesas. */
public record ModificarCentroResult(
        String codigo,
        String nombre,
        String direccion,
        String departamento,
        String municipio,
        long mesas,
        long capacidad,
        long ocupados) {

    static ModificarCentroResult desde(CentroConOcupacion datos) {
        Centro centro = datos.centro();
        return new ModificarCentroResult(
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
