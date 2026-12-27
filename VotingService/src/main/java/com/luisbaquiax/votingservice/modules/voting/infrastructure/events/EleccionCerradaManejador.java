package com.luisbaquiax.votingservice.modules.voting.infrastructure.events;

import com.luisbaquiax.electionsgt.eventos.contrato.SobreEvento;
import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;
import com.luisbaquiax.electionsgt.eventos.mensajeria.consumo.ManejadorEvento;
import com.luisbaquiax.votingservice.modules.voting.usecases.escrutar.application.EscrutarEleccionCommand;
import com.luisbaquiax.votingservice.modules.voting.usecases.escrutar.application.EscrutarEleccionUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
class EleccionCerradaManejador implements ManejadorEvento<EleccionCerrada> {

    private final EscrutarEleccionUseCase escrutarEleccion;

    @Override
    public TipoEvento<EleccionCerrada> tipo() {
        return EleccionCerrada.TIPO;
    }

    @Override
    public void manejar(SobreEvento<EleccionCerrada> evento) {
        log.info("Evento {} recibido: {}", tipo().nombre(), evento.idEvento());
        escrutarEleccion.ejecutar(new EscrutarEleccionCommand(evento.datos().eleccionId()));
    }
}
