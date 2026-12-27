package com.luisbaquiax.votingservice.modules.voting.infrastructure.events;

import com.luisbaquiax.electionsgt.eventos.contrato.SobreEvento;
import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;
import com.luisbaquiax.electionsgt.eventos.mensajeria.consumo.ManejadorEvento;
import com.luisbaquiax.votingservice.modules.shared.Cui;
import com.luisbaquiax.votingservice.modules.voting.usecases.registrarvotante.application.RegistrarVotanteCommand;
import com.luisbaquiax.votingservice.modules.voting.usecases.registrarvotante.application.RegistrarVotanteUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class EmpadronamientoConfirmadoManejador implements ManejadorEvento<EmpadronamientoConfirmado> {

    private final RegistrarVotanteUseCase registrarVotante;

    @Override
    public TipoEvento<EmpadronamientoConfirmado> tipo() {
        return EmpadronamientoConfirmado.TIPO;
    }

    @Override
    public void manejar(SobreEvento<EmpadronamientoConfirmado> evento) {
        EmpadronamientoConfirmado datos = evento.datos();
        registrarVotante.ejecutar(new RegistrarVotanteCommand(
                datos.eleccionId(),
                new Cui(datos.ciudadano()),
                datos.municipio(),
                datos.mesaId()));
    }
}
