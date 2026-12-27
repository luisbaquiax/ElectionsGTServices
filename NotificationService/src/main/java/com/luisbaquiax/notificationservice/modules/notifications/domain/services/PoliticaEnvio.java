package com.luisbaquiax.notificationservice.modules.notifications.domain.services;

import java.time.Duration;

/**
 * Cuántas veces se intenta enviar y cuánto se espera entre intentos.
 *
 * @param lote            notificaciones por ciclo de envío
 * @param reserva         cuánto queda apartada una notificación para la instancia que la envía
 * @param maximoIntentos  al agotarlos, la notificación queda FALLIDA
 * @param esperaInicial   espera tras el primer fallo; se duplica en cada uno
 * @param esperaMaxima    límite de la espera
 */
public record PoliticaEnvio(
        int lote,
        Duration reserva,
        int maximoIntentos,
        Duration esperaInicial,
        Duration esperaMaxima) {

    private static final int DUPLICACIONES_MAXIMAS = 20;

    public PoliticaEnvio {
        if (lote < 1 || maximoIntentos < 1)
            throw new IllegalArgumentException("El lote y los intentos deben ser mayores que cero.");
    }

    public boolean agotada(int intentos) {
        return intentos >= maximoIntentos;
    }

    /** @param intentos fallos acumulados, desde 1 */
    public Duration esperaTras(int intentos) {
        int duplicaciones = Math.clamp(intentos - 1, 0, DUPLICACIONES_MAXIMAS);
        Duration espera = esperaInicial.multipliedBy(1L << duplicaciones);
        return espera.compareTo(esperaMaxima) > 0 ? esperaMaxima : espera;
    }
}
