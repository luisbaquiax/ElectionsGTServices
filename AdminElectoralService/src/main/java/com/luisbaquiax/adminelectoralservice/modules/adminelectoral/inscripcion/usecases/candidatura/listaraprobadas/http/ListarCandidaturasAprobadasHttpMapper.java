package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.listaraprobadas.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.listaraprobadas.application.ListarCandidaturasAprobadasQuery;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.listaraprobadas.application.ListarCandidaturasAprobadasResult;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ListarCandidaturasAprobadasHttpMapper {

    private ListarCandidaturasAprobadasHttpMapper() {
    }

    static ListarCandidaturasAprobadasQuery aQuery(
            String eleccion,
            ListarCandidaturasAprobadasRequest request,
            SolicitudPagina pagina) {
        Cargo cargo = request.cargo() == null ? null : Cargo.valueOf(request.cargo());
        return new ListarCandidaturasAprobadasQuery(
                eleccion,
                cargo,
                request.municipio(),
                pagina);
    }

    /** La fotografía de una candidatura aprobada es pública. */
    static ListarCandidaturasAprobadasResponse aResponse(
            ListarCandidaturasAprobadasResult result) {
        return new ListarCandidaturasAprobadasResponse(
                result.id(),
                result.nombre(),
                result.cargo(),
                result.municipio(),
                new ListarCandidaturasAprobadasResponse.Postulante(
                        result.partido().id(),
                        result.partido().nombre(),
                        result.partido().siglas()),
                "/api/v1/archivos/" + result.fotografiaId());
    }
}
