package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.listar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Mesa;

/** Una mesa del listado. */
public record ListarMesasResult(String codigo, int capacidad, int ocupados, int disponibles) {

    static ListarMesasResult desde(Mesa mesa) {
        return new ListarMesasResult(
                mesa.codigo(),
                mesa.capacidad(),
                mesa.ocupados(),
                mesa.disponibles());
    }
}
