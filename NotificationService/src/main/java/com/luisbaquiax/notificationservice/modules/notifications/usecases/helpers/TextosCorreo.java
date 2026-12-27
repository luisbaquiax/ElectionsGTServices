package com.luisbaquiax.notificationservice.modules.notifications.usecases.helpers;

import com.luisbaquiax.notificationservice.modules.shared.HoraGuatemala;

import java.time.Instant;
import java.time.format.DateTimeFormatter;

/** Textos que comparten los correos. Nunca mencionan preferencias de voto. */
public final class TextosCorreo {

    /** Estado informado cuando se registra una cuenta o un empadronamiento. */
    public static final String REGISTRADO = "REGISTRADO";
    /** Estado de una solicitud recién enviada. */
    public static final String PENDIENTE = "PENDIENTE";

    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private TextosCorreo() {
    }

    public static String fecha(Instant instante) {
        return FECHA.format(HoraGuatemala.desde(instante)) + " (hora de Guatemala)";
    }

    /** @param anterior estado que tenía la solicitud; solo existe en una corrección */
    public static String asuntoEnvio(String tramite, String anterior) {
        return (anterior == null ? "Solicitud" : "Corrección") + " de " + tramite + " recibida";
    }
}
