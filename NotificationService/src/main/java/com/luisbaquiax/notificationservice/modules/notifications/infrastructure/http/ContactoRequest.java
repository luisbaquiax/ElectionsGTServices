package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.http;

/** Cuerpo de {@code POST /internal/cuentas/contacto}. El CUI no va en la URL. */
record ContactoRequest(String cui) {

    @Override
    public String toString() {
        return "ContactoRequest[datos omitidos]";
    }
}
