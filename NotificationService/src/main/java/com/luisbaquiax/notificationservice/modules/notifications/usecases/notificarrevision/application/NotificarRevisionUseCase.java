package com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarrevision.application;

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

/** Informa al representante el resultado de la revisión de un partido o una candidatura. */
@Service
@RequiredArgsConstructor
public class NotificarRevisionUseCase {

    private final INotificacionRepository notificaciones;
    private final Clock reloj;

    /** MANDATORY: se une a la transacción del consumidor, que marca el evento como procesado. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void ejecutar(NotificarRevisionCommand command) {
        String tramite = command.tramite() == TipoNotificacion.PARTIDO ? "partido" : "candidatura";
        notificaciones.guardar(Notificacion.pendiente(
                command.origen(),
                Destinatario.porCui(command.representante()),
                command.tramite(),
                command.solicitudId(),
                command.estado(),
                command.motivo(),
                new Contenido(
                        "Solicitud de " + tramite + ": " + command.estado(),
                        Map.of(
                                "tramite", tramite,
                                "nombre", command.nombre(),
                                "fecha", TextosCorreo.fecha(command.revisadaEn()))),
                reloj.instant()));
    }
}
