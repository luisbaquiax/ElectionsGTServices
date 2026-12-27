package com.luisbaquiax.votingservice.modules.voting.usecases.consultarparticipacion.http;

import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Nivel;
import com.luisbaquiax.votingservice.modules.voting.usecases.consultarparticipacion.application.ConsultarParticipacionQuery;
import com.luisbaquiax.votingservice.modules.voting.usecases.consultarparticipacion.application.ConsultarParticipacionResult;

final class ConsultarParticipacionHttpMapper {

    private ConsultarParticipacionHttpMapper() {
    }

    static ConsultarParticipacionQuery aQuery(
            String codigo,
            ConsultarParticipacionRequest request,
            SolicitudPagina solicitud) {

        return new ConsultarParticipacionQuery(
                codigo,
                aNivel(request),
                request.departamento(),
                request.municipio(),
                solicitud);
    }

    static ConsultarParticipacionResponse aResponse(ConsultarParticipacionResult ambito) {
        return new ConsultarParticipacionResponse(
                ambito.nivel(),
                ambito.departamento(),
                ambito.municipio(),
                ambito.empadronados(),
                ambito.papeletas(),
                ambito.porcentajeParticipacion(),
                ambito.abstencion(),
                ambito.porcentajeAbstencion());
    }

    private static Nivel aNivel(ConsultarParticipacionRequest request) {
        if (request.nivel() != null)
            return Nivel.valueOf(request.nivel());
        if (request.municipio() != null)
            return Nivel.MUNICIPAL;
        return request.departamento() != null ? Nivel.DEPARTAMENTAL : Nivel.NACIONAL;
    }
}
