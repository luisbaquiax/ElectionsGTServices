package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.descargardocumento.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.Solicitante;

public record DescargarDocumentoCandidaturaQuery(long id, Solicitante solicitante) {
}
