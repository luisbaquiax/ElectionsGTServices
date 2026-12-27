package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.listaraprobados.http;

/** Lo que ve cualquier persona: sin CUI, teléfono ni documentos. */
record ListarPartidosAprobadosResponse(long id, String nombre, String siglas, String logotipo) {
}
