package com.luisbaquiax.adminelectoralservice.modules.files.usecases.guardar.application;

import com.luisbaquiax.adminelectoralservice.modules.files.application.api.UsoArchivo;

/** @param usuarioId cuenta que lo sube */
public record GuardarArchivoCommand(
        UsoArchivo uso,
        String nombreOriginal,
        byte[] contenido,
        long usuarioId) {
}
