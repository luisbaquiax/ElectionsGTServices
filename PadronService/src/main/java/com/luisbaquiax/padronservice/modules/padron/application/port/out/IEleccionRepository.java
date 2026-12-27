package com.luisbaquiax.padronservice.modules.padron.application.port.out;

import com.luisbaquiax.padronservice.modules.padron.domain.models.EleccionReferencia;

import java.util.Optional;

public interface IEleccionRepository {

    Optional<EleccionReferencia> buscar(String codigo);

    void guardar(EleccionReferencia eleccion);
}
