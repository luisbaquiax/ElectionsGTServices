package com.luisbaquiax.padronservice.modules.padron.infrastructure.events;

import com.luisbaquiax.electionsgt.eventos.contrato.SobreEvento;
import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;
import com.luisbaquiax.electionsgt.eventos.mensajeria.consumo.ManejadorEvento;
import com.luisbaquiax.padronservice.modules.padron.usecases.registrareleccion.application.RegistrarEleccionCommand;
import com.luisbaquiax.padronservice.modules.padron.usecases.registrareleccion.application.RegistrarEleccionUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class EleccionProgramadaManejador implements ManejadorEvento<EleccionProgramada> {

    private final RegistrarEleccionUseCase registrarEleccion;

    @Override
    public TipoEvento<EleccionProgramada> tipo() {
        return EleccionProgramada.TIPO;
    }

    @Override
    public void manejar(SobreEvento<EleccionProgramada> evento) {
        EleccionProgramada datos = evento.datos();
        registrarEleccion.ejecutar(new RegistrarEleccionCommand(
                datos.eleccionId(),
                datos.codigo(),
                datos.nombre(),
                datos.limiteEmpadronamiento(),
                datos.inicioJornada()));
    }
}
