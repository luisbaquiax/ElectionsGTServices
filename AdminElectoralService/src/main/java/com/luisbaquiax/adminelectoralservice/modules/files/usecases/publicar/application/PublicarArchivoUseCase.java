package com.luisbaquiax.adminelectoralservice.modules.files.usecases.publicar.application;

import com.luisbaquiax.adminelectoralservice.modules.files.application.port.out.IArchivoRepository;
import com.luisbaquiax.adminelectoralservice.modules.files.domain.exceptions.StoredFileNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.files.domain.models.Archivo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Hace pública una imagen; participa en la transacción de quien llama. */
@Service
@RequiredArgsConstructor
public class PublicarArchivoUseCase {

    private final IArchivoRepository archivos;

    @Transactional
    public void ejecutar(PublicarArchivoCommand command) {
        Archivo archivo = archivos.buscarPorId(command.id())
                .orElseThrow(StoredFileNotFoundException::new);
        archivos.guardar(archivo.publicar());
    }
}
