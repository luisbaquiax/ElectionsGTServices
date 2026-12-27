package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.events;

import com.luisbaquiax.electionsgt.eventos.contrato.SobreEvento;
import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;
import com.luisbaquiax.electionsgt.eventos.mensajeria.consumo.ManejadorEvento;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Origen;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarcuenta.application.NotificarCuentaCommand;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarcuenta.application.NotificarCuentaUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
class CuentaRegistradaManejador implements ManejadorEvento<CuentaRegistrada> {

    private final NotificarCuentaUseCase notificarCuenta;

    @Override
    public TipoEvento<CuentaRegistrada> tipo() {
        return CuentaRegistrada.TIPO;
    }

    @Override
    public void manejar(SobreEvento<CuentaRegistrada> evento) {
        log.info("Evento {} recibido: {}", tipo().nombre(), evento.idEvento());
        CuentaRegistrada datos = evento.datos();
        notificarCuenta.ejecutar(new NotificarCuentaCommand(
                new Origen(evento.idEvento(), evento.traceId()),
                datos.usuarioId(),
                datos.correo(),
                datos.registradaEn()));
    }
}
