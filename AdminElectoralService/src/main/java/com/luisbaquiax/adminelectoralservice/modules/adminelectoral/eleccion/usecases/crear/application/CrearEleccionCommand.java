package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.crear.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Calendario;

import java.time.Instant;

/** Fechas ya convertidas a instantes. */
public record CrearEleccionCommand(
        String codigo,
        String nombre,
        Instant limitePartidos,
        Instant limiteCandidaturas,
        Instant limiteEmpadronamiento,
        Instant inicioJornada,
        Instant cierreJornada) {

    /** Lanza {@code InvalidCalendarException} si los plazos están desordenados. */
    Calendario calendario() {
        return new Calendario(
                limitePartidos,
                limiteCandidaturas,
                limiteEmpadronamiento,
                inicioJornada,
                cierreJornada);
    }
}
