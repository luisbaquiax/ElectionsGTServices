package com.luisbaquiax.notificationservice.modules.notifications.domain.models;

import com.luisbaquiax.notificationservice.modules.notifications.domain.exceptions.NotificationNotRetryableException;
import com.luisbaquiax.notificationservice.modules.notifications.domain.services.PoliticaEnvio;

import java.time.Instant;

/**
 * El id es nulo hasta guardarla. Los cambios devuelven una copia.
 *
 * @param referenciaId  id de la cuenta, el partido, la candidatura o el empadronamiento
 * @param estadoTramite estado informado al destinatario
 * @param motivo        nulo si el trámite no lo lleva
 */
public record Notificacion(
        Long id,
        Origen origen,
        Destinatario destinatario,
        TipoNotificacion tramite,
        long referenciaId,
        String estadoTramite,
        String motivo,
        Contenido contenido,
        Envio envio,
        Instant creadaEn) {

    public static Notificacion pendiente(
            Origen origen,
            Destinatario destinatario,
            TipoNotificacion tramite,
            long referenciaId,
            String estadoTramite,
            String motivo,
            Contenido contenido,
            Instant ahora) {

        return new Notificacion(
                null,
                origen,
                destinatario,
                tramite,
                referenciaId,
                estadoTramite,
                motivo,
                contenido,
                Envio.nuevo(ahora),
                ahora);
    }

    public Notificacion apartar(PoliticaEnvio politica, Instant ahora) {
        return con(destinatario, envio.apartado(politica, ahora));
    }

    public Notificacion conCorreo(String correo) {
        return con(new Destinatario(destinatario.cui(), correo), envio);
    }

    public Notificacion enviada(Instant ahora) {
        if (!destinatario.tieneCorreo())
            throw new IllegalStateException("No se puede enviar sin el correo del destinatario.");
        return con(destinatario, envio.completado(ahora));
    }

    public Notificacion fallida(String error, PoliticaEnvio politica, Instant ahora) {
        return con(destinatario, envio.fallido(error, politica, ahora));
    }

    public Notificacion aplazar(String causa, PoliticaEnvio politica, Instant ahora) {
        return con(destinatario, envio.aplazado(causa, politica, ahora));
    }

    public Notificacion descartar(String causa) {
        return con(destinatario, envio.descartado(causa));
    }

    /** Lanza {@code NotificationNotRetryableException} si no está FALLIDA. */
    public Notificacion reintentar(Instant ahora) {
        return con(destinatario, envio.reintentado(ahora));
    }

    private Notificacion con(Destinatario nuevoDestinatario, Envio nuevoEnvio) {
        return new Notificacion(
                id,
                origen,
                nuevoDestinatario,
                tramite,
                referenciaId,
                estadoTramite,
                motivo,
                contenido,
                nuevoEnvio,
                creadaEn);
    }

    /** Omite los datos personales para que no lleguen a los logs. */
    @Override
    public String toString() {
        return "Notificacion[id=" + id
                + ", tramite=" + tramite
                + ", estado=" + envio.estado() + "]";
    }
}
