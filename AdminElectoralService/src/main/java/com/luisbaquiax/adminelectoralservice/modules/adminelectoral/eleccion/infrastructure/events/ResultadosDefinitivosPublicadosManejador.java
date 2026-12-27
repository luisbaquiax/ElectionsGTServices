package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.infrastructure.events;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.marcarpublicada.application.MarcarPublicadaCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.marcarpublicada.application.MarcarPublicadaUseCase;
import com.luisbaquiax.electionsgt.eventos.contrato.SobreEvento;
import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;
import com.luisbaquiax.electionsgt.eventos.mensajeria.consumo.ManejadorEvento;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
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
        log.info("Evento {} recibido: {}", tipo().nombre(), evento.idEvento());
        marcarPublicada.ejecutar(new MarcarPublicadaCommand(evento.datos().eleccionId()));
    }
}
