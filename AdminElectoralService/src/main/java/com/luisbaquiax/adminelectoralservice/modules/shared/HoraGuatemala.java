package com.luisbaquiax.adminelectoralservice.modules.shared;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

/** Las fechas se guardan como instante y se leen y muestran en hora de Guatemala. */
public final class HoraGuatemala {

    public static final ZoneId ZONA = ZoneId.of("America/Guatemala");

    private HoraGuatemala() {
    }

    public static Instant aInstante(LocalDateTime fechaHora) {
        return fechaHora.atZone(ZONA).toInstant();
    }

    public static OffsetDateTime desde(Instant instante) {
        return instante.atZone(ZONA).toOffsetDateTime();
    }
}
