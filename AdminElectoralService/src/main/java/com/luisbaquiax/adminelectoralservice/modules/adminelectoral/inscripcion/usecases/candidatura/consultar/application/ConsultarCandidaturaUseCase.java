package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.consultar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.CandidacyNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.PartyNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Candidatura;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.helpers.DetalleCandidaturas;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** El personal consulta cualquier candidatura; un ciudadano, solo las de su partido. */
@Service
@RequiredArgsConstructor
public class ConsultarCandidaturaUseCase {

    private final IPartidoRepository partidos;
    private final ICandidaturaRepository candidaturas;
    private final DetalleCandidaturas detalle;

    @Transactional(readOnly = true)
    public ConsultarCandidaturaResult ejecutar(ConsultarCandidaturaQuery query) {
        Candidatura candidatura = candidaturas.buscar(query.id())
                .orElseThrow(CandidacyNotFoundException::new);
        Partido partido = partidos.buscar(candidatura.partidoId())
                .orElseThrow(PartyNotFoundException::new);
        query.solicitante().exigirAcceso(partido.representante());
        return ConsultarCandidaturaResult.desde(detalle.de(candidatura));
    }
}
