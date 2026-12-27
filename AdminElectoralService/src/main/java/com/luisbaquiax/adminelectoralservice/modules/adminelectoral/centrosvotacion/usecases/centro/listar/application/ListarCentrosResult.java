package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.listar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.readmodel.CentroConOcupacion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;

/** Un centro del listado. La capacidad es la suma de sus mesas. */
public record ListarCentrosResult(
        String codigo,
        String nombre,
        String direccion,
        String departamento,
        String municipio,
        long mesas,
        long capacidad,
        long ocupados) {

    static ListarCentrosResult desde(CentroConOcupacion datos) {
        Centro centro = datos.centro();
        return new ListarCentrosResult(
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
