package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.corregir.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.PartyNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.ArchivosSolicitud;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Corrige y reenvía un partido observado. Valida antes de subir los archivos;
 * la escritura ocurre en {@link CorregirPartidoTransaccion}, que vuelve a validar.
 */
@Service
@RequiredArgsConstructor
public class CorregirPartidoUseCase {

    private final IEleccionRepository elecciones;
    private final IPartidoRepository partidos;
    private final CorregirPartidoValidator validator;
    private final ArchivosSolicitud archivos;
    private final CorregirPartidoTransaccion transaccion;

    /**
     * Sin @Transactional a propósito: subir a MinIO dentro de una transacción
     * retendría una conexión (ADR 0004); escribe la clase *Transaccion.
     * Los archivos sustituidos se eliminan solo después de confirmar.
     */
    public CorregirPartidoResult ejecutar(CorregirPartidoCommand command) {
        Partido anterior = partidos.buscar(command.partidoId())
                .orElseThrow(PartyNotFoundException::new);
        command.solicitante().exigirPropia(anterior.representante());
        Eleccion eleccion = elecciones.buscarPorId(anterior.eleccionId())
                .orElseThrow(ElectionNotFoundException::new);
        validator.validar(eleccion, anterior, command);

        CorregirPartidoTransaccion.Correccion correccion = archivos.subirYEjecutar(
                command.logotipo(),
                command.documentacion(),
                command.solicitante().usuarioId(),
                (logotipoId, documentacionId) -> transaccion.registrar(
                        command, anterior.eleccionId(), logotipoId, documentacionId));

        Partido corregido = correccion.partido();
        archivos.eliminarSiCambio(anterior.logotipoId(), corregido.logotipoId());
        archivos.eliminarSiCambio(anterior.documentacionId(), corregido.documentacionId());
        return correccion.result();
    }
}
