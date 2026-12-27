package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.modificar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Mesa;

/** Mesa con su nueva capacidad. */
public record ModificarMesaResult(String codigo, int capacidad, int ocupados, int disponibles) {

    static ModificarMesaResult desde(Mesa mesa) {
        return new ModificarMesaResult(
                mesa.codigo(),
                mesa.capacidad(),
                mesa.ocupados(),
                mesa.disponibles());
    }
}
