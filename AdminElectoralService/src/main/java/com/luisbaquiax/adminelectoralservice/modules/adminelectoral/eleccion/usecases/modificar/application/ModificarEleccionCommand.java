package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.modificar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Calendario;

import java.time.Instant;

/** @param version versión que consultó el administrador */
public record ModificarEleccionCommand(
        String codigo,
        String nombre,
        Instant limitePartidos,
        Instant limiteCandidaturas,
        Instant limiteEmpadronamiento,
        Instant inicioJornada,
        Instant cierreJornada,
        long version) {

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
