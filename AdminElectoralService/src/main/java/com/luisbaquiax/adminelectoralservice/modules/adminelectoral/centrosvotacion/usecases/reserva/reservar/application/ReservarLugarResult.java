package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.reserva.reservar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Mesa;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Reserva;

import java.time.Instant;

/** Mesa asignada, con los datos que se le informan al ciudadano. */
public record ReservarLugarResult(
        long mesaId,
        String mesa,
        String centro,
        String nombreCentro,
        String direccion,
        Instant reservadaEn) {

    static ReservarLugarResult desde(Reserva reserva, Mesa mesa, Centro centro) {
        return new ReservarLugarResult(
                mesa.id(),
                mesa.codigo(),
                centro.codigo(),
                centro.nombre(),
                centro.direccion(),
                reserva.reservadaEn());
    }
}
