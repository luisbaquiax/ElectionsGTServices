package com.luisbaquiax.notificationservice.modules.notifications.application.port.out;

import com.luisbaquiax.notificationservice.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.notificationservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.notificationservice.modules.shared.application.api.pagination.SolicitudPagina;

import java.time.Instant;
import java.util.Optional;

public interface INotificacionRepository {

    /** Bloquea la fila hasta que termine la transacción. */
    Optional<Notificacion> bloquear(long id);

    /**
     * Bloquea la PENDIENTE más antigua cuyo intento ya venció. Omite las que otra instancia tiene
     * bloqueadas, en lugar de esperarlas.
     */
    Optional<Notificacion> bloquearSiguiente(Instant ahora);

    /** Las más recientes primero. Un estado nulo no filtra. */
    Pagina<Notificacion> listar(EstadoEnvio estado, SolicitudPagina solicitud);

    Notificacion guardar(Notificacion notificacion);
}
