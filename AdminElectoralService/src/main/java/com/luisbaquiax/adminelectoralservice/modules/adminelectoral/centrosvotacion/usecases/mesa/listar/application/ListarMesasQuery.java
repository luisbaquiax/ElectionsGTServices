package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.listar.application;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;

public record ListarMesasQuery(String eleccion, String centro, SolicitudPagina pagina) {
}
