package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.corregir.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.corregir.application.CorregirPartidoCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.corregir.application.CorregirPartidoResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.http.ArchivoHttp;
import com.luisbaquiax.adminelectoralservice.modules.shared.HoraGuatemala;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class CorregirPartidoHttpMapper {

    private CorregirPartidoHttpMapper() {
    }

    static CorregirPartidoCommand aCommand(
            long partidoId,
            CorregirPartidoRequest request,
            Solicitante solicitante) {
        return new CorregirPartidoCommand(
                partidoId,
                request.version(),
                request.nombre(),
                request.siglas(),
                request.telefono(),
                ArchivoHttp.leerOpcional(request.logotipo()),
                ArchivoHttp.leerOpcional(request.documentacion()),
                solicitante);
    }

    static CorregirPartidoResponse aResponse(CorregirPartidoResult result) {
        String ruta = "/api/v1/partidos/" + result.id();
        return new CorregirPartidoResponse(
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
                        .map(CorregirPartidoHttpMapper::aHistorial)
                        .toList());
    }

    private static CorregirPartidoResponse.Historial aHistorial(
            CorregirPartidoResult.Historial historial) {
        return new CorregirPartidoResponse.Historial(
                historial.anterior(),
                historial.nuevo(),
                historial.motivo(),
                historial.usuarioId(),
                HoraGuatemala.desde(historial.fecha()));
    }
}
