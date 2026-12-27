package com.luisbaquiax.padronservice.modules.padron.domain.models;

/** Mesa asignada, con los datos que tenía al reservar el lugar. */
public record MesaReservada(
        long mesaId,
        String mesa,
        String centro,
        String nombreCentro,
        String direccion) {
}
