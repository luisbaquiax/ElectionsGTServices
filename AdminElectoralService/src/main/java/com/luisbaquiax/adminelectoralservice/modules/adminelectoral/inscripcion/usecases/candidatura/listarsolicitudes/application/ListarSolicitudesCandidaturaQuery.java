package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.listarsolicitudes.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;

/** Un estado, cargo o municipio nulo no filtra. */
public record ListarSolicitudesCandidaturaQuery(
        EstadoSolicitud estado,
        Cargo cargo,
        String municipio,
        Solicitante solicitante,
        SolicitudPagina pagina) {
}
