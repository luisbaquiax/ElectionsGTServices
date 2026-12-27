package com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarcandidatura.application;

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
import java.util.HashMap;
import java.util.Map;

/** Avisa al representante que se recibió la solicitud de una candidatura, o su corrección. */
@Service
@RequiredArgsConstructor
public class NotificarCandidaturaUseCase {

    private static final String TRAMITE = "candidatura";

    private final INotificacionRepository notificaciones;
    private final Clock reloj;

    /** MANDATORY: se une a la transacción del consumidor, que marca el evento como procesado. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void ejecutar(NotificarCandidaturaCommand command) {
        notificaciones.guardar(Notificacion.pendiente(
                command.origen(),
                Destinatario.porCui(command.representante()),
                TipoNotificacion.CANDIDATURA,
                command.candidaturaId(),
                TextosCorreo.PENDIENTE,
                null,
                new Contenido(
                        TextosCorreo.asuntoEnvio(TRAMITE, command.anterior()),
                        datos(command)),
                reloj.instant()));
    }

    private static Map<String, String> datos(NotificarCandidaturaCommand command) {
        Map<String, String> datos = new HashMap<>();
        datos.put("tramite", TRAMITE);
        datos.put("nombre", command.nombre());
        datos.put("cargo", "PRESIDENCIA".equals(command.cargo()) ? "Presidencia" : "Alcaldía");
        datos.put("fecha", TextosCorreo.fecha(command.enviadaEn()));
        if (command.municipio() != null)
            datos.put("municipio", command.municipio());
        if (command.anterior() != null)
            datos.put("anterior", command.anterior());
        return datos;
    }
}
