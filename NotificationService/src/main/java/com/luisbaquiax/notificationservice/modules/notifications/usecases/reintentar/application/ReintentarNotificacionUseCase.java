package com.luisbaquiax.notificationservice.modules.notifications.usecases.reintentar.application;

import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.notificationservice.modules.notifications.domain.exceptions.NotificationNotFoundException;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Notificacion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

/** Devuelve una notificación FALLIDA a la cola de envío, con todos sus intentos. */
@Service
@RequiredArgsConstructor
public class ReintentarNotificacionUseCase {

    private final INotificacionRepository notificaciones;
    private final Clock reloj;

    /** Bloquea la fila: de dos reintentos simultáneos, el segundo ya no la encuentra FALLIDA. */
    @Transactional
    public ReintentarNotificacionResult ejecutar(ReintentarNotificacionCommand command) {
        Notificacion notificacion = notificaciones.bloquear(command.id())
                .orElseThrow(NotificationNotFoundException::new);
        return ReintentarNotificacionResult.desde(
                notificaciones.guardar(notificacion.reintentar(reloj.instant())));
    }
}
