package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.descargardocumento.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.PartyNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.ArchivosSolicitud;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** La documentación, para el personal o el representante del partido. */
@Service
@RequiredArgsConstructor
public class DescargarDocumentoPartidoUseCase {

    private final IPartidoRepository partidos;
    private final ArchivosSolicitud archivos;

    /** Sin @Transactional a propósito: el contenido se lee de MinIO (ADR 0004). */
    public DescargarDocumentoPartidoResult ejecutar(DescargarDocumentoPartidoQuery query) {
        Partido partido = partidos.buscar(query.id()).orElseThrow(PartyNotFoundException::new);
        query.solicitante().exigirAcceso(partido.representante());
        return DescargarDocumentoPartidoResult.desde(archivos.abrir(partido.documentacionId()));
    }
}
