package com.luisbaquiax.adminelectoralservice.modules.files.usecases.abrir.application;

import com.luisbaquiax.adminelectoralservice.modules.files.application.api.ArchivoContenido;
import com.luisbaquiax.adminelectoralservice.modules.files.application.port.out.IArchivoRepository;
import com.luisbaquiax.adminelectoralservice.modules.files.usecases.helpers.LectorArchivos;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Devuelve un archivo aunque sea privado. */
@Service
@RequiredArgsConstructor
public class AbrirArchivoUseCase {

    private final IArchivoRepository archivos;
    private final LectorArchivos lector;

    /** Sin @Transactional a propósito: el contenido se lee de MinIO (ADR 0004). */
    public ArchivoContenido ejecutar(AbrirArchivoQuery query) {
        return lector.leer(archivos.buscarPorId(query.id()));
    }
}
