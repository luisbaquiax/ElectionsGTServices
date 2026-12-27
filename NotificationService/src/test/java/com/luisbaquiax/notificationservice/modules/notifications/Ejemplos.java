package com.luisbaquiax.notificationservice.modules.notifications;

import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Contenido;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Destinatario;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Origen;
import com.luisbaquiax.notificationservice.modules.notifications.domain.services.PoliticaEnvio;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static com.luisbaquiax.notificationservice.modules.notifications.domain.models.TipoNotificacion.PARTIDO;

/** Notificaciones de ejemplo para las pruebas unitarias. */
public final class Ejemplos {

    public static final Instant AHORA = Instant.parse("2027-01-10T18:00:00Z");
    public static final String CUI = "1000000000101";
    public static final String CORREO = "ana@example.com";
    public static final PoliticaEnvio POLITICA = new PoliticaEnvio(
            5,
            Duration.ofMinutes(2),
            3,
            Duration.ofSeconds(10),
            Duration.ofSeconds(30));

    private Ejemplos() {
    }

    public static Notificacion pendiente(Destinatario destinatario) {
        return Notificacion.pendiente(
                new Origen(UUID.randomUUID(), "traza-1"),
                destinatario,
                PARTIDO,
                5,
                "APROBADO",
                null,
                new Contenido("Asunto", Map.of("nombre", "Alianza")),
                AHORA);
    }
}
