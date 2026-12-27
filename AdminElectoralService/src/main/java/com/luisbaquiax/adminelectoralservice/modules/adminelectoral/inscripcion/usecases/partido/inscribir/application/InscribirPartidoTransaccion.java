package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.inscribir.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events.PartidoEnviado;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Revision;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.RegistroRevision;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

/** Parte transaccional de la inscripción, con los archivos ya subidos. */
@Component
@RequiredArgsConstructor
public class InscribirPartidoTransaccion {

    private final IEleccionRepository elecciones;
    private final IPartidoRepository partidos;
    private final InscribirPartidoValidator validator;
    private final RegistroRevision registro;
    private final Clock reloj;

    /** El bloqueo compartido impide que la elección cambie de estado mientras se inscribe. */
    @Transactional
    public InscribirPartidoResult registrar(
            InscribirPartidoCommand command,
            long logotipoId,
            long documentacionId) {
        Eleccion eleccion = elecciones.bloquearCompartida(command.codigoEleccion())
                .orElseThrow(ElectionNotFoundException::new);
        validator.validar(eleccion, command);

        Instant ahora = reloj.instant();
        Partido partido = partidos.guardar(new Partido(
                null,
                eleccion.id(),
                command.nombre(),
                command.siglas(),
                command.telefono(),
                command.solicitante().cui(),
                logotipoId,
                documentacionId,
                EstadoSolicitud.PENDIENTE,
                0,
                ahora,
                ahora));
        Revision envio = registro.registrarEnvio(
                new PartidoEnviado(
                        partido.id(),
                        partido.nombre(),
                        partido.siglas(),
                        partido.representante().valor(),
                        null,
                        ahora),
                command.solicitante().usuarioId());
        return InscribirPartidoResult.desde(partido, eleccion.codigo(), envio);
    }
}
