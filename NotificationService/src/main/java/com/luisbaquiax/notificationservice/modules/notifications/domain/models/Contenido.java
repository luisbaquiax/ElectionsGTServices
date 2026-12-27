package com.luisbaquiax.notificationservice.modules.notifications.domain.models;

import java.util.Map;

/**
 * Lo que se guarda de un correo. El HTML se genera con la plantilla en cada envío.
 *
 * @param datos valores de la plantilla, ya con formato; nunca preferencias de voto
 */
public record Contenido(String asunto, Map<String, String> datos) {

    public Contenido {
        datos = Map.copyOf(datos);
    }
}
