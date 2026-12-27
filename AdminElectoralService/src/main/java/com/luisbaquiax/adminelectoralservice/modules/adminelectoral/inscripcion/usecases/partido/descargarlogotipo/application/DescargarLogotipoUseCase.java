package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.descargarlogotipo.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.PartyNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.ArchivosSolicitud;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** El logotipo, para el personal o el representante del partido. */
@Service
@RequiredArgsConstructor
public class DescargarLogotipoUseCase {

    private final IPartidoRepository partidos;
    private final ArchivosSolicitud archivos;

    /** Sin @Transactional a propósito: el contenido se lee de MinIO (ADR 0004). */
    public DescargarLogotipoResult ejecutar(DescargarLogotipoQuery query) {
        Partido partido = partidos.buscar(query.id()).orElseThrow(PartyNotFoundException::new);
        query.solicitante().exigirAcceso(partido.representante());
        return DescargarLogotipoResult.desde(archivos.abrir(partido.logotipoId()));
    }
}
