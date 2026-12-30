package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.corregir.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.corregir.application.CorregirCandidaturaCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.corregir.application.CorregirCandidaturaResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.http.ArchivoHttp;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;
import com.luisbaquiax.adminelectoralservice.modules.shared.HoraGuatemala;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class CorregirCandidaturaHttpMapper {

    private CorregirCandidaturaHttpMapper() {
    }

    /** Un municipio vacío equivale a no enviarlo. */
    static CorregirCandidaturaCommand aCommand(
            long id,
            CorregirCandidaturaRequest request,
            Solicitante solicitante) {
        String municipio = request.municipio();
        return new CorregirCandidaturaCommand(
                id,
                request.version(),
                new Cui(request.cui()),
                Cargo.valueOf(request.cargo()),
                municipio == null || municipio.isEmpty() ? null : municipio,
                ArchivoHttp.leerOpcional(request.fotografia()),
                ArchivoHttp.leerOpcional(request.documento()),
                solicitante);
    }

    static CorregirCandidaturaResponse aResponse(CorregirCandidaturaResult result) {
        String ruta = "/api/v1/candidaturas/" + result.id();
        return new CorregirCandidaturaResponse(
                result.id(),
                result.eleccion(),
                new CorregirCandidaturaResponse.Postulante(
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
                        .map(CorregirCandidaturaHttpMapper::aHistorial)
                        .toList());
    }

    private static CorregirCandidaturaResponse.Historial aHistorial(
            CorregirCandidaturaResult.Historial historial) {
        return new CorregirCandidaturaResponse.Historial(
                historial.anterior(),
                historial.nuevo(),
                historial.motivo(),
                historial.usuarioId(),
                HoraGuatemala.desde(historial.fecha()));
    }
}
