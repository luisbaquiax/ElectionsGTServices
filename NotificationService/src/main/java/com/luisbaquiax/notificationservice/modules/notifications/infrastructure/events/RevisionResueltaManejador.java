package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.events;

import com.luisbaquiax.electionsgt.eventos.contrato.SobreEvento;
import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;
import com.luisbaquiax.electionsgt.eventos.mensajeria.consumo.ManejadorEvento;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Origen;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarrevision.application.NotificarRevisionCommand;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarrevision.application.NotificarRevisionUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
class RevisionResueltaManejador implements ManejadorEvento<RevisionResuelta> {

    private final NotificarRevisionUseCase notificarRevision;

    @Override
    public TipoEvento<RevisionResuelta> tipo() {
        return RevisionResuelta.TIPO;
    }

    @Override
    public void manejar(SobreEvento<RevisionResuelta> evento) {
        log.info("Evento {} recibido: {}", tipo().nombre(), evento.idEvento());
        RevisionResuelta datos = evento.datos();
        notificarRevision.ejecutar(new NotificarRevisionCommand(
                new Origen(evento.idEvento(), evento.traceId()),
                datos.tramite(),
                datos.solicitudId(),
                datos.nombre(),
                datos.representante(),
                datos.estado(),
                datos.motivo(),
                datos.revisadaEn()));
    }
}
