package com.luisbaquiax.notificationservice.modules.notifications.domain.models;

import java.util.UUID;

/**
 * Evento que originó la notificación.
 *
 * @param eventoId único: un evento repetido no crea otra notificación
 * @param trazaId  traza de la petición original; nula si no la hubo
 */
public record Origen(UUID eventoId, String trazaId) {
}
