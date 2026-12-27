package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.listar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;

import java.time.OffsetDateTime;

/** Fechas en hora de Guatemala. */
record ListarEleccionesResponse(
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
