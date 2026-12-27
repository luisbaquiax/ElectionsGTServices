package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.descargardocumento.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.Solicitante;

public record DescargarDocumentoPartidoQuery(long id, Solicitante solicitante) {
}
