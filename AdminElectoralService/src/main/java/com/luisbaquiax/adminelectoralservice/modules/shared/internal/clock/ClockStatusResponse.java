package com.luisbaquiax.adminelectoralservice.modules.shared.internal.clock;

import java.time.OffsetDateTime;
import java.time.ZoneId;

record ClockStatusResponse(
        OffsetDateTime applicationTime,
        OffsetDateTime realTime,
        String zone,
        long offsetSeconds,
        boolean simulated) {

    static ClockStatusResponse desde(ConfigurableClock.Estado estado, ZoneId zona) {
        return new ClockStatusResponse(
                estado.horaAplicacion().atZone(zona).toOffsetDateTime(),
                estado.horaReal().atZone(zona).toOffsetDateTime(),
                zona.getId(),
                estado.desfase().toSeconds(),
                !estado.desfase().isZero());
    }
}
