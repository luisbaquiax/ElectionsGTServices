package com.luisbaquiax.votingservice.modules.voting.infrastructure.events;

import com.luisbaquiax.electionsgt.eventos.contrato.SobreEvento;
import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;
import com.luisbaquiax.electionsgt.eventos.mensajeria.consumo.ManejadorEvento;
import com.luisbaquiax.votingservice.modules.voting.usecases.abrireleccion.application.AbrirEleccionCommand;
import com.luisbaquiax.votingservice.modules.voting.usecases.abrireleccion.application.AbrirEleccionUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class EleccionAbiertaManejador implements ManejadorEvento<EleccionAbierta> {

    private final AbrirEleccionUseCase abrirEleccion;

    @Override
    public TipoEvento<EleccionAbierta> tipo() {
        return EleccionAbierta.TIPO;
    }

    @Override
    public void manejar(SobreEvento<EleccionAbierta> evento) {
        abrirEleccion.ejecutar(new AbrirEleccionCommand(evento.datos().eleccionId()));
    }
}
