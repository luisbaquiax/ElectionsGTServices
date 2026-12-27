package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.infrastructure.events;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.marcarpublicada.application.MarcarPublicadaCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.marcarpublicada.application.MarcarPublicadaUseCase;
import com.luisbaquiax.electionsgt.eventos.contrato.SobreEvento;
import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;
import com.luisbaquiax.electionsgt.eventos.mensajeria.consumo.ManejadorEvento;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class ResultadosDefinitivosPublicadosManejador
        implements ManejadorEvento<ResultadosDefinitivosPublicados> {

    private final MarcarPublicadaUseCase marcarPublicada;

    @Override
    public TipoEvento<ResultadosDefinitivosPublicados> tipo() {
        return ResultadosDefinitivosPublicados.TIPO;
    }

    @Override
    public void manejar(SobreEvento<ResultadosDefinitivosPublicados> evento) {
        marcarPublicada.ejecutar(new MarcarPublicadaCommand(evento.datos().eleccionId()));
    }
}
