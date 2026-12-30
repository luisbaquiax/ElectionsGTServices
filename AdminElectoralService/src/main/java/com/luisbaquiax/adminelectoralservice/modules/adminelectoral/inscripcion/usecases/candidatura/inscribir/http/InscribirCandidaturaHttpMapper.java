package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.inscribir.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.inscribir.application.InscribirCandidaturaCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.inscribir.application.InscribirCandidaturaResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.http.ArchivoHttp;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;
import com.luisbaquiax.adminelectoralservice.modules.shared.HoraGuatemala;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class InscribirCandidaturaHttpMapper {

    private InscribirCandidaturaHttpMapper() {
    }

    /** Un municipio vacío equivale a no enviarlo. */
    static InscribirCandidaturaCommand aCommand(
            String eleccion,
            InscribirCandidaturaRequest request,
            Solicitante solicitante) {
        String municipio = request.municipio();
        return new InscribirCandidaturaCommand(
                eleccion,
                new Cui(request.cui()),
                Cargo.valueOf(request.cargo()),
                municipio == null || municipio.isEmpty() ? null : municipio,
                ArchivoHttp.leer(request.fotografia()),
                ArchivoHttp.leer(request.documento()),
                solicitante);
    }

    static InscribirCandidaturaResponse aResponse(InscribirCandidaturaResult result) {
        String ruta = "/api/v1/candidaturas/" + result.id();
        return new InscribirCandidaturaResponse(
                result.id(),
                result.eleccion(),
                new InscribirCandidaturaResponse.Postulante(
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
                        .map(InscribirCandidaturaHttpMapper::aHistorial)
                        .toList());
    }

    private static InscribirCandidaturaResponse.Historial aHistorial(
            InscribirCandidaturaResult.Historial historial) {
        return new InscribirCandidaturaResponse.Historial(
                historial.anterior(),
                historial.nuevo(),
                historial.motivo(),
                historial.usuarioId(),
                HoraGuatemala.desde(historial.fecha()));
    }
}
