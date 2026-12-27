package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.consultar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.PartyNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.helpers.DetallePartidos;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** El personal consulta cualquier partido; un ciudadano, solo el que representa. */
@Service
@RequiredArgsConstructor
public class ConsultarPartidoUseCase {

    private final IPartidoRepository partidos;
    private final DetallePartidos detalle;

    @Transactional(readOnly = true)
    public ConsultarPartidoResult ejecutar(ConsultarPartidoQuery query) {
        Partido partido = partidos.buscar(query.id()).orElseThrow(PartyNotFoundException::new);
        query.solicitante().exigirAcceso(partido.representante());
        return ConsultarPartidoResult.desde(detalle.de(partido));
    }
}
