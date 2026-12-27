package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.http;

/** Solo el campo que se usa de la respuesta de Users. */
record ContactoResponse(String correo) {

    @Override
    public String toString() {
        return "ContactoResponse[datos omitidos]";
    }
}
