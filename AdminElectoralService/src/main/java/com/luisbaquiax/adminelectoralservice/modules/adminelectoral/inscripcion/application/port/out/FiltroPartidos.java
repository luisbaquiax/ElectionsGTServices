package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;

/** Un valor nulo no filtra. */
public record FiltroPartidos(Long eleccionId, EstadoSolicitud estado, Cui representante) {
}
