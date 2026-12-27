package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.mail;

import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.IPlantillaCorreo;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Mensaje;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Notificacion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Locale;

/** Plantillas de {@code templates/correo}, todas sobre {@code layout.html}. */
@Component
@RequiredArgsConstructor
class ThymeleafPlantillaCorreo implements IPlantillaCorreo {

    private static final Locale ESPANOL = Locale.forLanguageTag("es-GT");
    private static final String PENDIENTE = "PENDIENTE";

    private final ITemplateEngine motor;

    @Override
    public Mensaje llenar(Notificacion notificacion) {
        String asunto = notificacion.contenido().asunto();
        Context contexto = new Context(ESPANOL);
        notificacion.contenido().datos().forEach(contexto::setVariable);
        contexto.setVariable("asunto", asunto);
        contexto.setVariable("estado", notificacion.estadoTramite());
        contexto.setVariable("motivo", notificacion.motivo());
        return new Mensaje(
                asunto,
                motor.process("correo/" + plantilla(notificacion), contexto));
    }

    private static String plantilla(Notificacion notificacion) {
        return switch (notificacion.tramite()) {
            case CUENTA -> "cuenta-registrada";
            case PARTIDO, CANDIDATURA -> PENDIENTE.equals(notificacion.estadoTramite())
                    ? "solicitud-enviada"
                    : "solicitud-revisada";
            case EMPADRONAMIENTO -> "empadronamiento-confirmado";
        };
    }
}
