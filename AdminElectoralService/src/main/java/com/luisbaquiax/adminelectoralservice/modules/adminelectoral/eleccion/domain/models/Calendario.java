package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.InvalidCalendarException;

import java.time.Instant;

/** Plazos de una elección. No puede existir un calendario desordenado. */
public record Calendario(
        Instant limitePartidos,
        Instant limiteCandidaturas,
        Instant limiteEmpadronamiento,
        Instant inicioJornada,
        Instant cierreJornada) {

    public Calendario {
        exigir(limitePartidos.isBefore(limiteCandidaturas),
                "El límite de partidos debe ser anterior al de candidaturas.");
        exigir(limiteCandidaturas.isBefore(limiteEmpadronamiento),
                "El límite de candidaturas debe ser anterior al de empadronamiento.");
        exigir(!limiteEmpadronamiento.isAfter(inicioJornada),
                "El límite de empadronamiento no puede ser posterior al inicio de la jornada.");
        exigir(inicioJornada.isBefore(cierreJornada),
                "El inicio de la jornada debe ser anterior a su cierre.");
    }

    private static void exigir(boolean condicion, String mensaje) {
        if (!condicion)
            throw new InvalidCalendarException(mensaje);
    }
}
