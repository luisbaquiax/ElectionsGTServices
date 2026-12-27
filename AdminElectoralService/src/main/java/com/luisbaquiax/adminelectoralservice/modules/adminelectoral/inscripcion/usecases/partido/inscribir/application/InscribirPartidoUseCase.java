package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.inscribir.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.ArchivosSolicitud;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Inscribe un partido. Valida antes de subir los archivos para no subirlos en vano;
 * la escritura ocurre en {@link InscribirPartidoTransaccion}, que vuelve a validar.
 */
@Service
@RequiredArgsConstructor
public class InscribirPartidoUseCase {

    private final IEleccionRepository elecciones;
    private final InscribirPartidoValidator validator;
    private final ArchivosSolicitud archivos;
    private final InscribirPartidoTransaccion transaccion;

    /**
     * Sin @Transactional a propósito: subir a MinIO dentro de una transacción
     * retendría una conexión (ADR 0004); escribe la clase *Transaccion.
     */
    public InscribirPartidoResult ejecutar(InscribirPartidoCommand command) {
        Eleccion eleccion = elecciones.buscar(command.codigoEleccion())
                .orElseThrow(ElectionNotFoundException::new);
        validator.validar(eleccion, command);
        return archivos.subirYEjecutar(
                command.logotipo(),
                command.documentacion(),
                command.solicitante().usuarioId(),
                (logotipoId, documentacionId) ->
                        transaccion.registrar(command, logotipoId, documentacionId));
    }
}
