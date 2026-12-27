package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.ocupacion.consultar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.NivelOcupacion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.ocupacion.consultar.application.ConsultarOcupacionQuery;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.ocupacion.consultar.application.ConsultarOcupacionResult;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ConsultarOcupacionHttpMapper {

    private ConsultarOcupacionHttpMapper() {
    }

    static ConsultarOcupacionQuery aQuery(
            String eleccion,
            ConsultarOcupacionRequest request,
            SolicitudPagina pagina) {
        NivelOcupacion nivel = request.nivel() == null
                ? NivelOcupacion.DEPARTAMENTO
                : NivelOcupacion.valueOf(request.nivel());
        return new ConsultarOcupacionQuery(
                eleccion,
                nivel,
                request.departamento(),
                request.municipio(),
                request.centro(),
                pagina);
    }

    static ConsultarOcupacionResponse aResponse(ConsultarOcupacionResult result) {
        return new ConsultarOcupacionResponse(
                result.departamento(),
                result.municipio(),
                result.centro(),
                result.nombreCentro(),
                result.mesa(),
                result.capacidad(),
                result.ocupados(),
                result.disponibles());
    }
}
