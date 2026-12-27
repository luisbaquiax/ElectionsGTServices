package com.luisbaquiax.notificationservice.modules.notifications.domain.services;

import com.luisbaquiax.notificationservice.modules.notifications.Ejemplos;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class PoliticaEnvioTest {

    @Test
    void laEsperaSeDuplicaHastaLaMaxima() {
        assertThat(Ejemplos.POLITICA.esperaTras(1)).hasSeconds(10);
        assertThat(Ejemplos.POLITICA.esperaTras(2)).hasSeconds(20);
        assertThat(Ejemplos.POLITICA.esperaTras(3)).hasSeconds(30);
        assertThat(Ejemplos.POLITICA.esperaTras(1_000)).hasSeconds(30);
    }

    @Test
    void exigeAlMenosUnIntentoYUnaNotificacionPorCiclo() {
        assertThatIllegalArgumentException().isThrownBy(() -> politica(0, 1));
        assertThatIllegalArgumentException().isThrownBy(() -> politica(1, 0));
    }

    private static PoliticaEnvio politica(int lote, int intentos) {
        return new PoliticaEnvio(
                lote, Duration.ZERO, intentos, Duration.ZERO, Duration.ZERO);
    }
}
