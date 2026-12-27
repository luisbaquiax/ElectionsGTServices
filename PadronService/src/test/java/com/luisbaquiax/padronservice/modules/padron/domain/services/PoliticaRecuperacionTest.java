package com.luisbaquiax.padronservice.modules.padron.domain.services;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.AHORA;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.POLITICA;
import static org.assertj.core.api.Assertions.assertThat;

class PoliticaRecuperacionTest {

    @Test
    void laEsperaSeDuplicaHastaLaMaxima() {
        assertThat(espera(1)).isEqualTo(5);
        assertThat(espera(2)).isEqualTo(10);
        assertThat(espera(4)).isEqualTo(40);
        assertThat(espera(5)).isEqualTo(60);
        assertThat(espera(1_000)).isEqualTo(60);
    }

    private static long espera(int intentos) {
        return Duration.between(AHORA, POLITICA.siguienteIntento(intentos, AHORA)).toSeconds();
    }
}
