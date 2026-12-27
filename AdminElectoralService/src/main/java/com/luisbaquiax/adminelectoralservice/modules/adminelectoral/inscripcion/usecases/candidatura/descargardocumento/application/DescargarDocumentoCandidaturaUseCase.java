package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.descargardocumento.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.CandidacyNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.PartyNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Candidatura;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.ArchivosSolicitud;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** El documento legal, para el personal o el representante del partido. */
@Service
@RequiredArgsConstructor
public class DescargarDocumentoCandidaturaUseCase {

    private final ICandidaturaRepository candidaturas;
    private final IPartidoRepository partidos;
    private final ArchivosSolicitud archivos;

    /** Sin @Transactional a propósito: el contenido se lee de MinIO (ADR 0004). */
    public DescargarDocumentoCandidaturaResult ejecutar(DescargarDocumentoCandidaturaQuery query) {
        Candidatura candidatura = candidaturas.buscar(query.id())
                .orElseThrow(CandidacyNotFoundException::new);
        Partido partido = partidos.buscar(candidatura.partidoId())
                .orElseThrow(PartyNotFoundException::new);
        query.solicitante().exigirAcceso(partido.representante());
        return DescargarDocumentoCandidaturaResult.desde(archivos.abrir(candidatura.documentoId()));
    }
}
