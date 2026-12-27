package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.ocupacion.consultar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.NivelOcupacion;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;

/** Los códigos nulos no filtran. */
public record ConsultarOcupacionQuery(
        String eleccion,
        NivelOcupacion nivel,
        String departamento,
        String municipio,
        String centro,
        SolicitudPagina pagina) {
}
