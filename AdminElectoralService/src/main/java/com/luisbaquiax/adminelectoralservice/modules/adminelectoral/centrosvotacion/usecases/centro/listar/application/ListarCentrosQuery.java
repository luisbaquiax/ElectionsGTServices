package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.listar.application;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;

public record ListarCentrosQuery(String eleccion, SolicitudPagina pagina) {
}
