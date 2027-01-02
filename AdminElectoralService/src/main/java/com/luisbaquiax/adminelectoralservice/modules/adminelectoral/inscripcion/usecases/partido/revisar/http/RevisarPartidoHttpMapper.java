package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.revisar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.revisar.application.RevisarPartidoCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.revisar.application.RevisarPartidoResult;
import com.luisbaquiax.adminelectoralservice.modules.shared.HoraGuatemala;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class RevisarPartidoHttpMapper {

    private RevisarPartidoHttpMapper() {
    }

    static RevisarPartidoCommand aCommand(
            long id,
            RevisarPartidoRequest request,
            Solicitante revisor) {
        return new RevisarPartidoCommand(
                id,
                request.estado(),
                request.motivo(),
                request.version(),
                revisor);
    }

    static RevisarPartidoResponse aResponse(RevisarPartidoResult result) {
        String ruta = "/api/v1/partidos/" + result.id();
        return new RevisarPartidoResponse(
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
                result.historial().stream().map(RevisarPartidoHttpMapper::aHistorial).toList());
    }

    private static RevisarPartidoResponse.Historial aHistorial(
            RevisarPartidoResult.Historial historial) {
        return new RevisarPartidoResponse.Historial(
                historial.anterior(),
                historial.nuevo(),
                historial.motivo(),
                historial.usuarioId(),
                HoraGuatemala.desde(historial.fecha()));
    }
}
