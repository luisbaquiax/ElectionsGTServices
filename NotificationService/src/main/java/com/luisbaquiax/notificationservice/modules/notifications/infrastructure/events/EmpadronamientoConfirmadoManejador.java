package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.events;

import com.luisbaquiax.electionsgt.eventos.contrato.SobreEvento;
import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;
import com.luisbaquiax.electionsgt.eventos.mensajeria.consumo.ManejadorEvento;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Origen;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarempadronamiento.application.NotificarEmpadronamientoCommand;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarempadronamiento.application.NotificarEmpadronamientoUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class EmpadronamientoConfirmadoManejador implements ManejadorEvento<EmpadronamientoConfirmado> {

    private final NotificarEmpadronamientoUseCase notificarEmpadronamiento;

    @Override
    public TipoEvento<EmpadronamientoConfirmado> tipo() {
        return EmpadronamientoConfirmado.TIPO;
    }

    @Override
    public void manejar(SobreEvento<EmpadronamientoConfirmado> evento) {
        EmpadronamientoConfirmado datos = evento.datos();
        notificarEmpadronamiento.ejecutar(new NotificarEmpadronamientoCommand(
                new Origen(evento.idEvento(), evento.traceId()),
                datos.empadronamientoId(),
                datos.ciudadano(),
                datos.eleccion(),
                datos.centro(),
                datos.direccion(),
                datos.mesa(),
                datos.registradoEn()));
    }
}
