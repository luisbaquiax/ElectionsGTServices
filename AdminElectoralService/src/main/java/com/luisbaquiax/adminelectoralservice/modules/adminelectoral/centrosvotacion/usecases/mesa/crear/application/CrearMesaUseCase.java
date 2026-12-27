package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.crear.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.IMesaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Mesa;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.helpers.UbicacionMesas;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Crea una mesa en un centro de una elección en CONFIGURACION. */
@Service
@RequiredArgsConstructor
public class CrearMesaUseCase {

    private final UbicacionMesas ubicacion;
    private final IMesaRepository mesas;

    @Transactional
    public CrearMesaResult ejecutar(CrearMesaCommand command) {
        Centro centro = ubicacion.bloquearParaCambios(command.eleccion(), command.centro());
        Mesa mesa = mesas.guardar(new Mesa(
                null,
                centro.id(),
                command.codigo(),
                command.capacidad(),
                0));
        return CrearMesaResult.desde(mesa);
    }
}
