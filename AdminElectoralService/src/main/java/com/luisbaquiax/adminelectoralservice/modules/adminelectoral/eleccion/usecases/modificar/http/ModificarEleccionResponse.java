package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.modificar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;

import java.time.OffsetDateTime;

/** Fechas en hora de Guatemala. */
record ModificarEleccionResponse(
        String codigo,
        String nombre,
        EstadoEleccion estado,
        Calendario calendario,
        long version) {

    record Calendario(
            OffsetDateTime limitePartidos,
            OffsetDateTime limiteCandidaturas,
            OffsetDateTime limiteEmpadronamiento,
            OffsetDateTime inicioJornada,
            OffsetDateTime cierreJornada) {
    }
}
