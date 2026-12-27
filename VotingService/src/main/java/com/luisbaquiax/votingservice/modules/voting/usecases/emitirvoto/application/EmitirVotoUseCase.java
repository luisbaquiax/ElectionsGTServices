package com.luisbaquiax.votingservice.modules.voting.usecases.emitirvoto.application;

import com.luisbaquiax.votingservice.modules.voting.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IEleccionRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IPapeletaRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IParticipacionRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.exceptions.AlreadyVotedException;
import com.luisbaquiax.votingservice.modules.voting.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EleccionReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Papeleta;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Participacion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Seleccion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Votante;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmitirVotoUseCase {

    private final IEleccionRepository elecciones;
    private final ICandidaturaRepository candidaturas;
    private final IParticipacionRepository participaciones;
    private final IPapeletaRepository papeletas;
    private final EmitirVotoValidator validator;
    private final Clock reloj;

    /**
     * Confirma juntas la participación y la papeleta. La elección queda bloqueada en modo
     * compartido: el cierre espera a los votos en curso y los siguientes ya la ven cerrada.
     */
    @Transactional
    public EmitirVotoResult ejecutar(EmitirVotoCommand voto) {
        EleccionReferencia eleccion = elecciones.bloquearCompartida(voto.eleccion())
                .orElseThrow(ElectionNotFoundException::new);
        validator.validarQueNoHayaVotado(eleccion, voto.ciudadano());
        Votante asignado = validator.validarEmpadronado(
                eleccion,
                voto.ciudadano());
        Instant ahora = reloj.instant();
        eleccion.exigirVotacionEnCurso(ahora);
        Papeleta papeleta = Papeleta.emitir(
                eleccion.id(),
                asignado.municipio(),
                elegir(voto.opciones()),
                candidaturas.listarPapeleta(eleccion.id(), asignado.municipio()));
        Participacion participacion = new Participacion(
                eleccion.id(),
                voto.ciudadano(),
                asignado.mesaId(),
                ahora);
        if (!participaciones.registrar(participacion))
            throw new AlreadyVotedException();
        papeletas.guardar(papeleta);
        return new EmitirVotoResult(voto.eleccion(), ahora);
    }

    private static List<Seleccion> elegir(List<EmitirVotoCommand.Opcion> opciones) {
        return opciones.stream()
                .map(opcion -> Seleccion.elegir(
                        opcion.cargo(),
                        opcion.candidaturaId(),
                        opcion.votoEnBlanco()))
                .toList();
    }
}
