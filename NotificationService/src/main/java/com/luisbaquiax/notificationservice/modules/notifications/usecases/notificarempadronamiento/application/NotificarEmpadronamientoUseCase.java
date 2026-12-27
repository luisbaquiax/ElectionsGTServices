package com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarempadronamiento.application;

import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Contenido;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Destinatario;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.TipoNotificacion;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.helpers.TextosCorreo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Map;

/** Informa al ciudadano el centro y la mesa que se le asignaron. */
@Service
@RequiredArgsConstructor
public class NotificarEmpadronamientoUseCase {

    private final INotificacionRepository notificaciones;
    private final Clock reloj;

    /** MANDATORY: se une a la transacción del consumidor, que marca el evento como procesado. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void ejecutar(NotificarEmpadronamientoCommand command) {
        notificaciones.guardar(Notificacion.pendiente(
                command.origen(),
                Destinatario.porCui(command.ciudadano()),
                TipoNotificacion.EMPADRONAMIENTO,
                command.empadronamientoId(),
                TextosCorreo.REGISTRADO,
                null,
                new Contenido(
                        "Empadronamiento confirmado",
                        Map.of(
                                "eleccion", command.eleccion(),
                                "centro", command.centro(),
                                "direccion", command.direccion(),
                                "mesa", command.mesa(),
                                "fecha", TextosCorreo.fecha(command.registradoEn()))),
                reloj.instant()));
    }
}
