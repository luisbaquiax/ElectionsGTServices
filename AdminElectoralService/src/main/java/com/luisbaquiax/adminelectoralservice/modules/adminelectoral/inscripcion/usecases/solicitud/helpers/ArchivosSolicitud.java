package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers;

import com.luisbaquiax.adminelectoralservice.modules.files.application.api.ArchivoContenido;
import com.luisbaquiax.adminelectoralservice.modules.files.application.api.IArchivoStorage;
import com.luisbaquiax.adminelectoralservice.modules.files.application.api.NuevoArchivo;
import com.luisbaquiax.adminelectoralservice.modules.files.application.api.UsoArchivo;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

/** Sube la imagen y el documento de una solicitud y los elimina si la operación falla. */
@Component
@RequiredArgsConstructor
public class ArchivosSolicitud {

    private static final Logger LOG = LoggerFactory.getLogger(ArchivosSolicitud.class);

    private final IArchivoStorage archivos;

    /**
     * Debe llamarse sin una transacción abierta.
     *
     * @param operacion recibe los ids de la imagen y del documento; nulo si no se envió
     */
    public <T> T subirYEjecutar(
            ArchivoSubido imagen,
            ArchivoSubido documento,
            long usuarioId,
            BiFunction<Long, Long, T> operacion) {

        List<Long> subidos = new ArrayList<>();
        try {
            Long imagenId = subir(UsoArchivo.IMAGEN, imagen, usuarioId, subidos);
            Long documentoId = subir(UsoArchivo.DOCUMENTO, documento, usuarioId, subidos);
            return operacion.apply(imagenId, documentoId);
        } catch (RuntimeException ex) {
            subidos.forEach(this::eliminar);
            throw ex;
        }
    }

    /** Elimina el archivo anterior si la corrección, ya confirmada, lo sustituyó. */
    public void eliminarSiCambio(long anterior, long actual) {
        if (anterior != actual)
            eliminar(anterior);
    }

    public void publicar(long id) {
        archivos.publicar(id);
    }

    public ArchivoContenido abrir(long id) {
        return archivos.abrir(id);
    }

    private Long subir(
            UsoArchivo uso,
            ArchivoSubido archivo,
            long usuarioId,
            List<Long> subidos) {

        if (archivo == null)
            return null;
        long id = archivos.guardar(new NuevoArchivo(
                uso,
                archivo.nombre(),
                archivo.contenido(),
                usuarioId));
        subidos.add(id);
        return id;
    }

    /** Un fallo al limpiar no cambia el resultado de la operación. */
    private void eliminar(long id) {
        try {
            archivos.eliminar(id);
        } catch (RuntimeException ex) {
            LOG.warn("No se pudo eliminar el archivo {}", id, ex);
        }
    }
}
