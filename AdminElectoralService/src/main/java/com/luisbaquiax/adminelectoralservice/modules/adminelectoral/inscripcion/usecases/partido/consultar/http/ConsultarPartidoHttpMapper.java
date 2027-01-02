package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.consultar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.consultar.application.ConsultarPartidoResult;
import com.luisbaquiax.adminelectoralservice.modules.shared.HoraGuatemala;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ConsultarPartidoHttpMapper {

    private ConsultarPartidoHttpMapper() {
    }

    static ConsultarPartidoResponse aResponse(ConsultarPartidoResult result) {
        String ruta = "/api/v1/partidos/" + result.id();
        return new ConsultarPartidoResponse(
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
                result.historial().stream().map(ConsultarPartidoHttpMapper::aHistorial).toList());
    }

    private static ConsultarPartidoResponse.Historial aHistorial(
            ConsultarPartidoResult.Historial historial) {
        return new ConsultarPartidoResponse.Historial(
                historial.anterior(),
                historial.nuevo(),
                historial.motivo(),
                historial.usuarioId(),
                HoraGuatemala.desde(historial.fecha()));
    }
}
