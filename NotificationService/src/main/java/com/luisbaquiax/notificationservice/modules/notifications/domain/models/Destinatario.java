package com.luisbaquiax.notificationservice.modules.notifications.domain.models;

/**
 * A quién se notifica. Los avisos de trámites solo traen el CUI: el correo se pide a Users al enviar.
 *
 * @param cui    nulo si el evento ya trae el correo
 * @param correo nulo mientras no se conozca
 */
public record Destinatario(String cui, String correo) {

    public Destinatario {
        if (cui == null && correo == null)
            throw new IllegalArgumentException("El destinatario necesita un CUI o un correo.");
    }

    public static Destinatario porCui(String cui) {
        return new Destinatario(cui, null);
    }

    public static Destinatario porCorreo(String correo) {
        return new Destinatario(null, correo);
    }

    public boolean tieneCorreo() {
        return correo != null;
    }

    /** Omite los datos personales para que no lleguen a los logs. */
    @Override
    public String toString() {
        return "Destinatario[datos omitidos]";
    }
}
