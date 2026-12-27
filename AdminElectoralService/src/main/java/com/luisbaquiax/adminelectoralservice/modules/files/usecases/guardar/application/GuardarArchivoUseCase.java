package com.luisbaquiax.adminelectoralservice.modules.files.usecases.guardar.application;

import com.luisbaquiax.adminelectoralservice.modules.files.application.port.out.IArchivoRepository;
import com.luisbaquiax.adminelectoralservice.modules.files.application.port.out.IObjetoStorage;
import com.luisbaquiax.adminelectoralservice.modules.files.domain.models.Archivo;
import com.luisbaquiax.adminelectoralservice.modules.files.domain.models.Visibilidad;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.UUID;

/** Sube el contenido y después guarda sus metadatos. */
@Service
@RequiredArgsConstructor
public class GuardarArchivoUseCase {

    private static final int NOMBRE_MAXIMO = 255;

    private final GuardarArchivoValidator validator;
    private final IObjetoStorage objetos;
    private final IArchivoRepository archivos;
    private final Clock reloj;

    /**
     * Sin @Transactional a propósito: la subida puede tardar y no debe retener una conexión
     * (ADR 0004). La única escritura en la base es el registro de metadatos.
     *
     * @return el id del archivo
     */
    public long ejecutar(GuardarArchivoCommand command) {
        String tipo = validator.validar(command.uso(), command.contenido());
        // La clave no revela el CUI ni el nombre original.
        String clave = UUID.randomUUID().toString();
        String bucket = objetos.subir(clave, tipo, command.contenido());
        try {
            return archivos.guardar(new Archivo(
                    null,
                    bucket,
                    clave,
                    normalizarNombre(command.nombreOriginal()),
                    tipo,
                    command.contenido().length,
                    Visibilidad.PRIVATE,
                    command.usuarioId(),
                    reloj.instant())).id();
        } catch (RuntimeException ex) {
            compensar(bucket, clave, ex);
            throw ex;
        }
    }

    private void compensar(String bucket, String clave, RuntimeException original) {
        try {
            objetos.eliminar(bucket, clave);
        } catch (RuntimeException ex) {
            original.addSuppressed(ex);
        }
    }

    /** Quita rutas y caracteres de control, y ajusta el nombre a la columna. */
    private static String normalizarNombre(String original) {
        String nombre = original == null ? "" : original
                .substring(Math.max(original.lastIndexOf('/'), original.lastIndexOf('\\')) + 1)
                .replaceAll("\\p{Cntrl}", "")
                .strip();
        if (nombre.isEmpty())
            return "archivo";
        if (nombre.codePointCount(0, nombre.length()) <= NOMBRE_MAXIMO)
            return nombre;
        return nombre.substring(0, nombre.offsetByCodePoints(0, NOMBRE_MAXIMO));
    }
}
