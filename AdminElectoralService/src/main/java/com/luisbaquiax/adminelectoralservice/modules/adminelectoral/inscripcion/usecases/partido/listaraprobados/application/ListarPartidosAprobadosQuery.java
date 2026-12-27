package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.listaraprobados.application;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;

public record ListarPartidosAprobadosQuery(String eleccion, SolicitudPagina pagina) {
}
