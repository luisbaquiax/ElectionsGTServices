package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.cambiarestado.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Calendario;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;

import java.time.Instant;

/** Elección en su nuevo estado. */
public record CambiarEstadoResult(
        String codigo,
        String nombre,
        EstadoEleccion estado,
        Instant limitePartidos,
        Instant limiteCandidaturas,
        Instant limiteEmpadronamiento,
        Instant inicioJornada,
        Instant cierreJornada,
        long version) {

    static CambiarEstadoResult desde(Eleccion eleccion) {
        Calendario calendario = eleccion.calendario();
        return new CambiarEstadoResult(
                eleccion.codigo(),
                eleccion.nombre(),
                eleccion.estado(),
                calendario.limitePartidos(),
                calendario.limiteCandidaturas(),
                calendario.limiteEmpadronamiento(),
                calendario.inicioJornada(),
                calendario.cierreJornada(),
                eleccion.version());
    }
}
