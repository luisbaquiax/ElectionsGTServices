package com.luisbaquiax.adminelectoralservice.modules.shared.clock;

import com.luisbaquiax.adminelectoralservice.modules.shared.internal.clock.ConfigurableClock;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;

class ConfigurableClockTest {

    private static final ZoneId GUATEMALA = ZoneId.of("America/Guatemala");
    private static final Instant REAL = Instant.parse("2026-12-17T18:00:00Z");

    private final ConfigurableClock base = new ConfigurableClock(Clock.fixed(REAL, GUATEMALA));
    private final ConfigurableClock reloj = new ConfigurableClock(base);

    @Test
    void usaLaHoraRealSiNoSeSimula() {
        assertThat(reloj.instant()).isEqualTo(REAL);
        assertThat(reloj.estado().desfase()).isZero();
    }

    @Test
    void simulaFechasFuturasYPasadasEnHoraDeGuatemala() {
        reloj.simular(LocalDateTime.parse("2027-06-27T07:00:00"));
        assertThat(reloj.instant()).isEqualTo("2027-06-27T13:00:00Z");

        reloj.simular(LocalDateTime.parse("2020-01-01T00:00:00"));
        assertThat(reloj.instant()).isEqualTo("2020-01-01T06:00:00Z");
    }

    @Test
    void elTiempoSimuladoSigueAvanzando() {
        reloj.simular(LocalDateTime.parse("2027-06-27T07:00:00"));

        base.simular(LocalDateTime.ofInstant(REAL, GUATEMALA).plus(Duration.ofMinutes(5)));

        assertThat(reloj.instant()).isEqualTo("2027-06-27T13:05:00Z");
    }

    @Test
    void vuelveALaHoraReal() {
        reloj.simular(LocalDateTime.parse("2027-06-27T07:00:00"));

        assertThat(reloj.restablecer().horaAplicacion()).isEqualTo(REAL);
        assertThat(reloj.instant()).isEqualTo(REAL);
    }
}
