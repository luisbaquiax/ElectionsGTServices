package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.revisar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.revisar.application.RevisarCandidaturaCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.revisar.application.RevisarCandidaturaResult;
import com.luisbaquiax.adminelectoralservice.modules.shared.HoraGuatemala;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class RevisarCandidaturaHttpMapper {

    private RevisarCandidaturaHttpMapper() {
    }

    static RevisarCandidaturaCommand aCommand(
            long id,
            RevisarCandidaturaRequest request,
            Solicitante revisor) {
        return new RevisarCandidaturaCommand(
                id,
                request.estado(),
                request.motivo(),
                request.version(),
                revisor);
    }

    static RevisarCandidaturaResponse aResponse(RevisarCandidaturaResult result) {
        String ruta = "/api/v1/candidaturas/" + result.id();
        return new RevisarCandidaturaResponse(
                result.id(),
                result.eleccion(),
                new RevisarCandidaturaResponse.Postulante(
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
                result.historial().stream().map(RevisarCandidaturaHttpMapper::aHistorial).toList());
    }

    private static RevisarCandidaturaResponse.Historial aHistorial(
            RevisarCandidaturaResult.Historial historial) {
        return new RevisarCandidaturaResponse.Historial(
                historial.anterior(),
                historial.nuevo(),
                historial.motivo(),
                historial.usuarioId(),
                HoraGuatemala.desde(historial.fecha()));
    }
}
