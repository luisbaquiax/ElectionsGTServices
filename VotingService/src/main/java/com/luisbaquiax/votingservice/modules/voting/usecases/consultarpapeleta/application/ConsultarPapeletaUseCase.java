package com.luisbaquiax.votingservice.modules.voting.usecases.consultarpapeleta.application;

import com.luisbaquiax.votingservice.modules.voting.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IPadronRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IParticipacionRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.exceptions.NotRegisteredToVoteException;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EleccionReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Votante;
import com.luisbaquiax.votingservice.modules.voting.usecases.helpers.BuscadorEleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConsultarPapeletaUseCase {

    private final BuscadorEleccion elecciones;
    private final IPadronRepository padron;
    private final ICandidaturaRepository candidaturas;
    private final IParticipacionRepository participaciones;

    /** No depende del estado: quien está empadronado ya tiene la papeleta congelada. */
    @Transactional(readOnly = true)
    public ConsultarPapeletaResult ejecutar(ConsultarPapeletaQuery query) {
        EleccionReferencia eleccion = elecciones.buscar(query.eleccion());
        Votante asignado = padron.buscar(eleccion.id(), query.ciudadano())
                .orElseThrow(NotRegisteredToVoteException::new);
        return new ConsultarPapeletaResult(
                eleccion.codigo(),
                asignado.municipio(),
                participaciones.existe(eleccion.id(), query.ciudadano()),
                candidaturas.listarPapeleta(eleccion.id(), asignado.municipio()));
    }
}
