package com.luisbaquiax.adminelectoralservice.modules.files.application;

import com.luisbaquiax.adminelectoralservice.modules.files.application.api.ArchivoContenido;
import com.luisbaquiax.adminelectoralservice.modules.files.application.api.IArchivoStorage;
import com.luisbaquiax.adminelectoralservice.modules.files.application.api.NuevoArchivo;
import com.luisbaquiax.adminelectoralservice.modules.files.usecases.abrir.application.AbrirArchivoQuery;
import com.luisbaquiax.adminelectoralservice.modules.files.usecases.abrir.application.AbrirArchivoUseCase;
import com.luisbaquiax.adminelectoralservice.modules.files.usecases.eliminar.application.EliminarArchivoCommand;
import com.luisbaquiax.adminelectoralservice.modules.files.usecases.eliminar.application.EliminarArchivoUseCase;
import com.luisbaquiax.adminelectoralservice.modules.files.usecases.guardar.application.GuardarArchivoCommand;
import com.luisbaquiax.adminelectoralservice.modules.files.usecases.guardar.application.GuardarArchivoUseCase;
import com.luisbaquiax.adminelectoralservice.modules.files.usecases.publicar.application.PublicarArchivoCommand;
import com.luisbaquiax.adminelectoralservice.modules.files.usecases.publicar.application.PublicarArchivoUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** {@code NEVER} impide retener una conexión de la base mientras responde el almacenamiento. */
@Service
@RequiredArgsConstructor
class ArchivoApi implements IArchivoStorage {

    private final GuardarArchivoUseCase guardarArchivo;
    private final AbrirArchivoUseCase abrirArchivo;
    private final PublicarArchivoUseCase publicarArchivo;
    private final EliminarArchivoUseCase eliminarArchivo;

    @Override
    @Transactional(propagation = Propagation.NEVER)
    public long guardar(NuevoArchivo archivo) {
        return guardarArchivo.ejecutar(new GuardarArchivoCommand(
                archivo.uso(),
                archivo.nombreOriginal(),
                archivo.contenido(),
                archivo.usuarioId()));
    }

    @Override
    @Transactional(propagation = Propagation.NEVER)
    public ArchivoContenido abrir(long id) {
        return abrirArchivo.ejecutar(new AbrirArchivoQuery(id));
    }

    @Override
    public void publicar(long id) {
        publicarArchivo.ejecutar(new PublicarArchivoCommand(id));
    }

    @Override
    @Transactional(propagation = Propagation.NEVER)
    public void eliminar(long id) {
        eliminarArchivo.ejecutar(new EliminarArchivoCommand(id));
    }
}
