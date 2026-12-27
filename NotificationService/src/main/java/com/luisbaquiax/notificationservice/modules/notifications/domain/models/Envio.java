package com.luisbaquiax.notificationservice.modules.notifications.domain.models;

import com.luisbaquiax.notificationservice.modules.notifications.domain.exceptions.NotificationNotRetryableException;
import com.luisbaquiax.notificationservice.modules.notifications.domain.services.PoliticaEnvio;

import java.time.Instant;

/**
 * Estado e intentos del envío. Las transiciones solo se hacen con sus métodos.
 *
 * <pre>
 * PENDIENTE → ENVIADA
 * PENDIENTE → PENDIENTE, con otro intento programado
 * PENDIENTE → FALLIDA → PENDIENTE, si el administrador la reintenta
 * </pre>
 *
 * @param proximoIntentoEn nulo si ya no se reintenta
 * @param ultimoError      nulo si no ha fallado o si ya se envió
 */
public record Envio(
        EstadoEnvio estado,
        int intentos,
        Instant ultimoIntentoEn,
        Instant proximoIntentoEn,
        String ultimoError,
        Instant enviadaEn) {

    static Envio nuevo(Instant ahora) {
        return new Envio(EstadoEnvio.PENDIENTE, 0, null, ahora, null, null);
    }

    /** La aparta para una instancia. Si esta se detiene, otra la toma al vencer la reserva. */
    Envio apartado(PoliticaEnvio politica, Instant ahora) {
        exigirPendiente();
        return new Envio(
                estado,
                intentos,
                ultimoIntentoEn,
                ahora.plus(politica.reserva()),
                ultimoError,
                null);
    }

    Envio completado(Instant ahora) {
        exigirPendiente();
        return new Envio(EstadoEnvio.ENVIADA, intentos + 1, ahora, null, null, ahora);
    }

    /** Programa otro intento o, si era el último permitido, queda FALLIDA. */
    Envio fallido(String error, PoliticaEnvio politica, Instant ahora) {
        exigirPendiente();
        int realizados = intentos + 1;
        if (politica.agotada(realizados))
            return new Envio(EstadoEnvio.FALLIDA, realizados, ahora, null, error, null);
        return new Envio(
                EstadoEnvio.PENDIENTE,
                realizados,
                ahora,
                ahora.plus(politica.esperaTras(realizados)),
                error,
                null);
    }

    /** No se llegó a enviar, así que no gasta un intento. */
    Envio aplazado(String causa, PoliticaEnvio politica, Instant ahora) {
        exigirPendiente();
        return new Envio(
                EstadoEnvio.PENDIENTE,
                intentos,
                ultimoIntentoEn,
                ahora.plus(politica.esperaInicial()),
                causa,
                null);
    }

    /** Fallo definitivo: repetirlo daría el mismo resultado. */
    Envio descartado(String causa) {
        exigirPendiente();
        return new Envio(EstadoEnvio.FALLIDA, intentos, ultimoIntentoEn, null, causa, null);
    }

    /** Comienza otro ciclo completo de intentos. */
    Envio reintentado(Instant ahora) {
        if (estado != EstadoEnvio.FALLIDA)
            throw new NotificationNotRetryableException();
        return new Envio(EstadoEnvio.PENDIENTE, 0, ultimoIntentoEn, ahora, ultimoError, null);
    }

    private void exigirPendiente() {
        if (estado != EstadoEnvio.PENDIENTE)
            throw new IllegalStateException("La notificación ya no está pendiente: " + estado);
    }
}
