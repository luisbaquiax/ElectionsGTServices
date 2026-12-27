package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.reserva.reservar.application;

import java.util.UUID;

/** @param municipio residencia del ciudadano, verificada por quien solicita la reserva */
public record ReservarLugarCommand(UUID sagaId, long eleccionId, String municipio) {
}
