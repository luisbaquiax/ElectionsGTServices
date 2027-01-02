package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.revisar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events.RevisionResuelta;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.PartyNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.services.FlujoRevision;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.helpers.DetallePartidos;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.ArchivosSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.RegistroRevision;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

/** Aprueba, observa o rechaza un partido pendiente. */
@Service
@RequiredArgsConstructor
public class RevisarPartidoUseCase {

    private final IEleccionRepository elecciones;
    private final IPartidoRepository partidos;
    private final ArchivosSolicitud archivos;
    private final RegistroRevision registro;
    private final DetallePartidos detalle;
    private final Clock reloj;

    /** Aprobar hace público el logotipo en la misma transacción. */
    @Transactional
    public RevisarPartidoResult ejecutar(RevisarPartidoCommand command) {
        // Respuesta temprana, antes de consultar; la entidad también lo exige al revisar.
        FlujoRevision.exigirMotivo(command.estado(), command.motivo());
        Partido partido = partidos.buscar(command.partidoId())
                .orElseThrow(PartyNotFoundException::new);
        elecciones.bloquearCompartidaPorId(partido.eleccionId())
                .orElseThrow(ElectionNotFoundException::new)
                .exigirConfiguracion();
        Instant ahora = reloj.instant();
        Partido revisado = partido.revisar(
                command.estado(),
                command.motivo(),
                command.version(),
                ahora);

        revisado = partidos.guardar(revisado);
        if (revisado.estado() == EstadoSolicitud.APROBADO)
            archivos.publicar(revisado.logotipoId());
        registro.registrarResolucion(
                new RevisionResuelta(
                        TipoTramite.PARTIDO,
                        revisado.id(),
                        revisado.nombre(),
                        revisado.representante().valor(),
                        revisado.estado(),
                        command.motivo(),
                        ahora),
                command.revisor().usuarioId());
        return RevisarPartidoResult.desde(detalle.de(revisado));
    }
}
