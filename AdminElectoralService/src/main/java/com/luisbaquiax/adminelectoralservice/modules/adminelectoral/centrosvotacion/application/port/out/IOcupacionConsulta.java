package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.NivelOcupacion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Ocupacion;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;

public interface IOcupacionConsulta {

    Pagina<Ocupacion> listar(
            long eleccionId,
            NivelOcupacion nivel,
            FiltroUbicacion filtro,
            SolicitudPagina solicitud);
}
