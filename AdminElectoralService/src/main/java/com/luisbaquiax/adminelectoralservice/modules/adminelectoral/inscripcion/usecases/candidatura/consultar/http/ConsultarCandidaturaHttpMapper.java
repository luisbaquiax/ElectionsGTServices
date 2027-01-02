package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.consultar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.consultar.application.ConsultarCandidaturaResult;
import com.luisbaquiax.adminelectoralservice.modules.shared.HoraGuatemala;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ConsultarCandidaturaHttpMapper {

    private ConsultarCandidaturaHttpMapper() {
    }

    static ConsultarCandidaturaResponse aResponse(ConsultarCandidaturaResult result) {
        String ruta = "/api/v1/candidaturas/" + result.id();
        return new ConsultarCandidaturaResponse(
                result.id(),
                result.eleccion(),
                new ConsultarCandidaturaResponse.Postulante(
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
                        .map(ConsultarCandidaturaHttpMapper::aHistorial)
                        .toList());
    }

    private static ConsultarCandidaturaResponse.Historial aHistorial(
            ConsultarCandidaturaResult.Historial historial) {
        return new ConsultarCandidaturaResponse.Historial(
                historial.anterior(),
                historial.nuevo(),
                historial.motivo(),
                historial.usuarioId(),
                HoraGuatemala.desde(historial.fecha()));
    }
}
