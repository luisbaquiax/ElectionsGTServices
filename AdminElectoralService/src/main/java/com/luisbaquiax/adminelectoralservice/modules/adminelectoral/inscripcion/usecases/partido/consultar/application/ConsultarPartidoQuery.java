package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.consultar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.Solicitante;

public record ConsultarPartidoQuery(long id, Solicitante solicitante) {
}
