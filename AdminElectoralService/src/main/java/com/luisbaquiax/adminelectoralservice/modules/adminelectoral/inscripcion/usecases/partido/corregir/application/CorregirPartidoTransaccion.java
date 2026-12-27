package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.corregir.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events.PartidoEnviado;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IRevisionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Revision;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.PartyNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.RegistroRevision;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

/** Parte transaccional de la corrección, con los archivos nuevos ya subidos. */
@Component
@RequiredArgsConstructor
public class CorregirPartidoTransaccion {

    private final IEleccionRepository elecciones;
    private final IPartidoRepository partidos;
    private final IRevisionRepository revisiones;
    private final CorregirPartidoValidator validator;
    private final RegistroRevision registro;
    private final Clock reloj;

    /** El partido corregido, para limpiar los archivos sustituidos, y el resultado. */
    record Correccion(Partido partido, CorregirPartidoResult result) {
    }

    /**
     * El bloqueo compartido impide que la elección cambie de estado mientras se corrige.
     *
     * @param logotipoId      nulo para conservar el actual
     * @param documentacionId nulo para conservar la actual
     */
    @Transactional
    public Correccion registrar(
            CorregirPartidoCommand command,
            long eleccionId,
            Long logotipoId,
            Long documentacionId) {
        Eleccion eleccion = elecciones.bloquearCompartidaPorId(eleccionId)
                .orElseThrow(ElectionNotFoundException::new);
        Partido actual = partidos.buscar(command.partidoId())
                .orElseThrow(PartyNotFoundException::new);
        validator.validar(eleccion, actual, command);

        Instant ahora = reloj.instant();
        Partido corregido = partidos.guardar(actual.corregir(
                command.nombre(),
                command.siglas(),
                command.telefono(),
                logotipoId == null ? actual.logotipoId() : logotipoId,
                documentacionId == null ? actual.documentacionId() : documentacionId,
                ahora));
        registro.registrarEnvio(
                new PartidoEnviado(
                        corregido.id(),
                        corregido.nombre(),
                        corregido.siglas(),
                        corregido.representante().valor(),
                        actual.estado(),
                        ahora),
                command.solicitante().usuarioId());

        List<Revision> historial = revisiones
                .buscar(TipoTramite.PARTIDO, List.of(corregido.id()))
                .getOrDefault(corregido.id(), List.of());
        return new Correccion(
                corregido,
                CorregirPartidoResult.desde(corregido, eleccion.codigo(), historial));
    }
}
