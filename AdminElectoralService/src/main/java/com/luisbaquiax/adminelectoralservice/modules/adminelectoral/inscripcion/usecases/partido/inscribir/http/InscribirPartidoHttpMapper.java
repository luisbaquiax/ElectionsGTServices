package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.inscribir.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.inscribir.application.InscribirPartidoCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.inscribir.application.InscribirPartidoResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.http.ArchivoHttp;
import com.luisbaquiax.adminelectoralservice.modules.shared.HoraGuatemala;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class InscribirPartidoHttpMapper {

    private InscribirPartidoHttpMapper() {
    }

    static InscribirPartidoCommand aCommand(
            String codigoEleccion,
            InscribirPartidoRequest request,
            Solicitante solicitante) {
        return new InscribirPartidoCommand(
                codigoEleccion,
                request.nombre(),
                request.siglas(),
                request.telefono(),
                ArchivoHttp.leer(request.logotipo()),
                ArchivoHttp.leer(request.documentacion()),
                solicitante);
    }

    static InscribirPartidoResponse aResponse(InscribirPartidoResult result) {
        String ruta = "/api/v1/partidos/" + result.id();
        return new InscribirPartidoResponse(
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
                        .map(InscribirPartidoHttpMapper::aHistorial)
                        .toList());
    }

    private static InscribirPartidoResponse.Historial aHistorial(
            InscribirPartidoResult.Historial historial) {
        return new InscribirPartidoResponse.Historial(
                historial.anterior(),
                historial.nuevo(),
                historial.motivo(),
                historial.usuarioId(),
                HoraGuatemala.desde(historial.fecha()));
    }
}
