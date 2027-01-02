package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.revisar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events.RevisionResuelta;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.CandidacyNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.PartyNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Candidatura;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.services.FlujoRevision;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.helpers.DetalleCandidaturas;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.ArchivosSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.RegistroRevision;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

/** Aprueba, observa o rechaza una candidatura pendiente. */
@Service
@RequiredArgsConstructor
public class RevisarCandidaturaUseCase {

    private final IEleccionRepository elecciones;
    private final IPartidoRepository partidos;
    private final ICandidaturaRepository candidaturas;
    private final ArchivosSolicitud archivos;
    private final RegistroRevision registro;
    private final DetalleCandidaturas detalle;
    private final Clock reloj;

    /** Aprobar hace pública la fotografía en la misma transacción. */
    @Transactional
    public RevisarCandidaturaResult ejecutar(RevisarCandidaturaCommand command) {
        // Respuesta temprana, antes de consultar; la entidad también lo exige al revisar.
        FlujoRevision.exigirMotivo(command.estado(), command.motivo());
        Candidatura candidatura = candidaturas.buscar(command.candidaturaId())
                .orElseThrow(CandidacyNotFoundException::new);
        elecciones.bloquearCompartidaPorId(candidatura.eleccionId())
                .orElseThrow(ElectionNotFoundException::new)
                .exigirConfiguracion();
        Instant ahora = reloj.instant();
        Candidatura revisada = candidatura.revisar(
                command.estado(),
                command.motivo(),
                command.version(),
                ahora);

        revisada = candidaturas.guardar(revisada);
        if (revisada.estado() == EstadoSolicitud.APROBADO)
            archivos.publicar(revisada.fotografiaId());
        Partido partido = partidos.buscar(revisada.partidoId())
                .orElseThrow(PartyNotFoundException::new);
        registro.registrarResolucion(
                new RevisionResuelta(
                        TipoTramite.CANDIDATURA,
                        revisada.id(),
                        revisada.nombre(),
                        partido.representante().valor(),
                        revisada.estado(),
                        command.motivo(),
                        ahora),
                command.revisor().usuarioId());
        return RevisarCandidaturaResult.desde(detalle.de(revisada));
    }
}
