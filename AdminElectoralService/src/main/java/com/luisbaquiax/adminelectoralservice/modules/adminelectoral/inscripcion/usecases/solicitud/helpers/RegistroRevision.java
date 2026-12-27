package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers;

import com.luisbaquiax.electionsgt.eventos.mensajeria.publicacion.RegistroOutbox;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events.CandidaturaEnviada;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events.PartidoEnviado;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events.RevisionResuelta;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IRevisionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Revision;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Guarda el historial y deja en el outbox el aviso de los envíos y las resoluciones.
 * Requiere una transacción abierta: el outbox rechaza el registro si no la hay.
 */
@Component
@RequiredArgsConstructor
public class RegistroRevision {

    private final IRevisionRepository revisiones;
    private final RegistroOutbox outbox;

    /** @return la entrada que se agregó al historial */
    public Revision registrarEnvio(PartidoEnviado envio, long usuarioId) {
        Revision revision = agregarEnvio(
                TipoTramite.PARTIDO,
                envio.partidoId(),
                envio.anterior(),
                usuarioId,
                envio.enviadoEn());
        outbox.registrar(
                PartidoEnviado.TIPO,
                envio.partidoId(),
                envio.enviadoEn(),
                envio);
        return revision;
    }

    /** @return la entrada que se agregó al historial */
    public Revision registrarEnvio(CandidaturaEnviada envio, long usuarioId) {
        Revision revision = agregarEnvio(
                TipoTramite.CANDIDATURA,
                envio.candidaturaId(),
                envio.anterior(),
                usuarioId,
                envio.enviadaEn());
        outbox.registrar(
                CandidaturaEnviada.TIPO,
                envio.candidaturaId(),
                envio.enviadaEn(),
                envio);
        return revision;
    }

    /** Solicitud nueva o reenviada por su representante. */
    private Revision agregarEnvio(
            TipoTramite tramite,
            long solicitudId,
            EstadoSolicitud anterior,
            long usuarioId,
            Instant ahora) {
        Revision revision = new Revision(
                anterior,
                EstadoSolicitud.PENDIENTE,
                null,
                usuarioId,
                ahora);
        revisiones.agregar(tramite, solicitudId, revision);
        return revision;
    }

    public void registrarResolucion(RevisionResuelta resolucion, long usuarioId) {
        revisiones.agregar(resolucion.tramite(), resolucion.solicitudId(), new Revision(
                EstadoSolicitud.PENDIENTE,
                resolucion.estado(),
                resolucion.motivo(),
                usuarioId,
                resolucion.revisadaEn()));
        outbox.registrar(
                RevisionResuelta.TIPO,
                resolucion.solicitudId(),
                resolucion.revisadaEn(),
                resolucion);
    }
}
