package com.luisbaquiax.adminelectoralservice.modules.files.usecases.helpers;

import com.luisbaquiax.adminelectoralservice.modules.files.application.api.ArchivoContenido;
import com.luisbaquiax.adminelectoralservice.modules.files.application.port.out.IObjetoStorage;
import com.luisbaquiax.adminelectoralservice.modules.files.domain.exceptions.StoredFileNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.files.domain.models.Archivo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Lee de MinIO el contenido de un archivo registrado. */
@Component
@RequiredArgsConstructor
public class LectorArchivos {

    private final IObjetoStorage objetos;

    public ArchivoContenido leer(Optional<Archivo> encontrado) {
        Archivo archivo = encontrado.orElseThrow(StoredFileNotFoundException::new);
        return new ArchivoContenido(
                archivo.id(),
                archivo.nombreOriginal(),
                archivo.tipoContenido(),
                objetos.leer(archivo.bucket(), archivo.clave()));
    }
}
