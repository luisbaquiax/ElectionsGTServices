package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.crear.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Mesa;

/** Mesa recién creada, sin ocupados. */
public record CrearMesaResult(String codigo, int capacidad, int ocupados, int disponibles) {

    static CrearMesaResult desde(Mesa mesa) {
        return new CrearMesaResult(
                mesa.codigo(),
                mesa.capacidad(),
                mesa.ocupados(),
                mesa.disponibles());
    }
}
