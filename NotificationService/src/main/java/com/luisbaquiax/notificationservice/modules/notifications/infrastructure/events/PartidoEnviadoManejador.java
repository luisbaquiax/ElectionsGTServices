package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.events;

import com.luisbaquiax.electionsgt.eventos.contrato.SobreEvento;
import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;
import com.luisbaquiax.electionsgt.eventos.mensajeria.consumo.ManejadorEvento;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Origen;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarpartido.application.NotificarPartidoCommand;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarpartido.application.NotificarPartidoUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class PartidoEnviadoManejador implements ManejadorEvento<PartidoEnviado> {

    private final NotificarPartidoUseCase notificarPartido;

    @Override
    public TipoEvento<PartidoEnviado> tipo() {
        return PartidoEnviado.TIPO;
    }

    @Override
    public void manejar(SobreEvento<PartidoEnviado> evento) {
        PartidoEnviado datos = evento.datos();
        notificarPartido.ejecutar(new NotificarPartidoCommand(
                new Origen(evento.idEvento(), evento.traceId()),
                datos.partidoId(),
                datos.nombre(),
                datos.siglas(),
                datos.representante(),
                datos.anterior(),
                datos.enviadoEn()));
    }
}
