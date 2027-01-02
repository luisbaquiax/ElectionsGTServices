package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.listarsolicitudes.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.listarsolicitudes.application.ListarSolicitudesCandidaturaQuery;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.listarsolicitudes.application.ListarSolicitudesCandidaturaResult;
import com.luisbaquiax.adminelectoralservice.modules.shared.HoraGuatemala;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ListarSolicitudesCandidaturaHttpMapper {

    private ListarSolicitudesCandidaturaHttpMapper() {
    }

    static ListarSolicitudesCandidaturaQuery aQuery(
            ListarSolicitudesCandidaturaRequest request,
            Solicitante solicitante,
            SolicitudPagina pagina) {
        EstadoSolicitud estado = request.estado() == null
                ? null
                : EstadoSolicitud.valueOf(request.estado());
        Cargo cargo = request.cargo() == null ? null : Cargo.valueOf(request.cargo());
        return new ListarSolicitudesCandidaturaQuery(
                estado,
                cargo,
                request.municipio(),
                solicitante,
                pagina);
    }

    static ListarSolicitudesCandidaturaResponse aResponse(
            ListarSolicitudesCandidaturaResult result) {
        String ruta = "/api/v1/candidaturas/" + result.id();
        return new ListarSolicitudesCandidaturaResponse(
                result.id(),
                result.eleccion(),
                new ListarSolicitudesCandidaturaResponse.Postulante(
                        result.partido().id(),
                        result.partido().nombre(),
                        result.partido().siglas()),
                result.cui(),
                result.nombre(),
                result.cargo(),
                result.municipio(),
                result.estado(),
                ruta + "/fotografia",
                ruta + "/documento",
                HoraGuatemala.desde(result.creadaEn()),
                HoraGuatemala.desde(result.actualizadaEn()),
                result.version(),
                result.historial().stream()
                        .map(ListarSolicitudesCandidaturaHttpMapper::aHistorial)
                        .toList());
    }

    private static ListarSolicitudesCandidaturaResponse.Historial aHistorial(
            ListarSolicitudesCandidaturaResult.Historial historial) {
        return new ListarSolicitudesCandidaturaResponse.Historial(
                historial.anterior(),
                historial.nuevo(),
                historial.motivo(),
                historial.usuarioId(),
                HoraGuatemala.desde(historial.fecha()));
    }
}
