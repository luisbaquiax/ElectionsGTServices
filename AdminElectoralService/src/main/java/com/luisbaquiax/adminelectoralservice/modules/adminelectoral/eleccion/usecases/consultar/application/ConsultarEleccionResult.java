package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.consultar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Calendario;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;

import java.time.Instant;

/** Una elección y su calendario. */
public record ConsultarEleccionResult(
        String codigo,
        String nombre,
        EstadoEleccion estado,
        Instant limitePartidos,
        Instant limiteCandidaturas,
        Instant limiteEmpadronamiento,
        Instant inicioJornada,
        Instant cierreJornada,
        long version) {

    static ConsultarEleccionResult desde(Eleccion eleccion) {
        Calendario calendario = eleccion.calendario();
        return new ConsultarEleccionResult(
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
