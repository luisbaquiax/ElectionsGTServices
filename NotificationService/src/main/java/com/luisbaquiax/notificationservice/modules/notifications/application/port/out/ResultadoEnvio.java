package com.luisbaquiax.notificationservice.modules.notifications.application.port.out;

/** @param error causa corta, sin credenciales ni contenido; nula si el servidor lo aceptó */
public record ResultadoEnvio(String error) {

    public static ResultadoEnvio correcto() {
        return new ResultadoEnvio(null);
    }

    public static ResultadoEnvio fallido(String error) {
        return new ResultadoEnvio(error);
    }

    public boolean esCorrecto() {
        return error == null;
    }
}
