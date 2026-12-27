package com.luisbaquiax.padronservice.modules.padron.domain.services;

import java.time.Duration;
import java.time.Instant;

/**
 * Cuándo se retoma una SAGA que no ha terminado.
 *
 * @param lote          cuántas se retoman como máximo en cada ciclo
 * @param margen        tiempo durante el cual se supone que alguien la está ejecutando
 * @param esperaInicial espera tras el primer intento fallido de liberar; se duplica en cada uno
 * @param esperaMaxima  límite de esa espera
 */
public record PoliticaRecuperacion(
        int lote,
        Duration margen,
        Duration esperaInicial,
        Duration esperaMaxima) {

    private static final int MAXIMO_DUPLICACIONES = 20;

    public Instant trasMargen(Instant ahora) {
        return ahora.plus(margen);
    }

    /** @param intentos cuántos intentos de liberar han fallado, contando el último */
    public Instant siguienteIntento(int intentos, Instant ahora) {
        int duplicaciones = Math.clamp(intentos - 1L, 0, MAXIMO_DUPLICACIONES);
        Duration espera = esperaInicial.multipliedBy(1L << duplicaciones);
        return ahora.plus(espera.compareTo(esperaMaxima) < 0 ? espera : esperaMaxima);
    }
}
