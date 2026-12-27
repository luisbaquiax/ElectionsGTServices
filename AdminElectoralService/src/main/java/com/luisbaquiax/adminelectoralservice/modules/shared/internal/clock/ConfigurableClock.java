package com.luisbaquiax.adminelectoralservice.modules.shared.internal.clock;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Reloj de pruebas: suma un desfase a la hora real, por lo que el tiempo sigue avanzando.
 * Adaptado de configurable-clock-demo. Los casos de uso solo deben conocer {@link Clock}.
 */
public class ConfigurableClock extends Clock {

    private final Clock base;
    private volatile Duration desfase = Duration.ZERO;

    public ConfigurableClock(Clock base) {
        this.base = base;
    }

    /** La fecha se interpreta en la zona del reloj base. */
    public Estado simular(LocalDateTime fechaHora) {
        Instant real = base.instant();
        Duration nuevo = Duration.between(real, fechaHora.atZone(getZone()).toInstant());
        desfase = nuevo;
        return new Estado(real, nuevo);
    }

    public Estado restablecer() {
        desfase = Duration.ZERO;
        return estado();
    }

    public Estado estado() {
        return new Estado(base.instant(), desfase);
    }

    @Override
    public Instant instant() {
        return base.instant().plus(desfase);
    }

    @Override
    public ZoneId getZone() {
        return base.getZone();
    }

    @Override
    public Clock withZone(ZoneId zona) {
        return Clock.offset(base.withZone(zona), desfase);
    }

    public record Estado(Instant horaReal, Duration desfase) {

        public Instant horaAplicacion() {
            return horaReal.plus(desfase);
        }
    }
}
