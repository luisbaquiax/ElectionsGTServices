package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.listarsolicitudes.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.listarsolicitudes.application.ListarSolicitudesPartidoQuery;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.listarsolicitudes.application.ListarSolicitudesPartidoResult;
import com.luisbaquiax.adminelectoralservice.modules.shared.HoraGuatemala;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ListarSolicitudesPartidoHttpMapper {

    private ListarSolicitudesPartidoHttpMapper() {
    }

    static ListarSolicitudesPartidoQuery aQuery(
            ListarSolicitudesPartidoRequest request,
            Solicitante solicitante,
            SolicitudPagina pagina) {
        EstadoSolicitud estado = request.estado() == null
                ? null
                : EstadoSolicitud.valueOf(request.estado());
        return new ListarSolicitudesPartidoQuery(estado, solicitante, pagina);
    }

    static ListarSolicitudesPartidoResponse aResponse(ListarSolicitudesPartidoResult result) {
        String ruta = "/api/v1/partidos/" + result.id();
        return new ListarSolicitudesPartidoResponse(
                result.id(),
                result.eleccion(),
                result.nombre(),
                result.siglas(),
                result.telefono(),
                result.representante(),
                result.estado(),
                ruta + "/logotipo",
                ruta + "/documento",
                HoraGuatemala.desde(result.creadoEn()),
                HoraGuatemala.desde(result.actualizadoEn()),
                result.version(),
                result.historial().stream()
                        .map(ListarSolicitudesPartidoHttpMapper::aHistorial)
                        .toList());
    }

    private static ListarSolicitudesPartidoResponse.Historial aHistorial(
            ListarSolicitudesPartidoResult.Historial historial) {
        return new ListarSolicitudesPartidoResponse.Historial(
                historial.anterior(),
                historial.nuevo(),
                historial.motivo(),
                historial.usuarioId(),
                HoraGuatemala.desde(historial.fecha()));
    }
}
