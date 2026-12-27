package com.luisbaquiax.votingservice.modules.voting.usecases.consultarparticipacion.application;

import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Nivel;

/** Ámbitos pedidos. Departamento y municipio nulos no filtran. */
public record ConsultarParticipacionQuery(
        String eleccion,
        Nivel nivel,
        String departamento,
        String municipio,
        SolicitudPagina pagina) {

    public boolean admite(String otroDepartamento, String otroMunicipio) {
        return (departamento == null || departamento.equals(otroDepartamento))
                && (municipio == null || municipio.equals(otroMunicipio));
    }
}
