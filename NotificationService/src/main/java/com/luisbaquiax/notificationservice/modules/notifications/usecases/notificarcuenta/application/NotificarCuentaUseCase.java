package com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarcuenta.application;

import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Contenido;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Destinatario;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.TipoNotificacion;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.enviarpendientes.application.EnviarPendientesUseCase;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.helpers.TextosCorreo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Map;

/** Bienvenida a quien se registró. Es el único evento que ya trae el correo. */
@Service
@RequiredArgsConstructor
public class NotificarCuentaUseCase {

    private final INotificacionRepository notificaciones;
    private final Clock reloj;

    /**
     * MANDATORY: se une a la transacción del consumidor, que también marca el evento como procesado.
     * Solo guarda la notificación; EnviarPendientesUseCase la envía después.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void ejecutar(NotificarCuentaCommand command) {
        notificaciones.guardar(Notificacion.pendiente(
                command.origen(),
                Destinatario.porCorreo(command.correo()),
                TipoNotificacion.CUENTA,
                command.usuarioId(),
                TextosCorreo.REGISTRADO,
                null,
                new Contenido(
                        "Cuenta registrada",
                        Map.of("fecha", TextosCorreo.fecha(command.registradaEn()))),
                reloj.instant()));
    }
}
