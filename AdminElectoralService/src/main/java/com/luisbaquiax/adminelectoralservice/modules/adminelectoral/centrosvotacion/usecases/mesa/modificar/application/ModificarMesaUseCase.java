package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.modificar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.IMesaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.exceptions.TableNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Mesa;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.helpers.UbicacionMesas;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Modifica la capacidad de una mesa en CONFIGURACION. */
@Service
@RequiredArgsConstructor
public class ModificarMesaUseCase {

    private final UbicacionMesas ubicacion;
    private final IMesaRepository mesas;

    @Transactional
    public ModificarMesaResult ejecutar(ModificarMesaCommand command) {
        Centro centro = ubicacion.bloquearParaCambios(command.eleccion(), command.centro());
        Mesa mesa = mesas.buscar(centro.id(), command.codigo())
                .orElseThrow(TableNotFoundException::new);
        return ModificarMesaResult.desde(mesas.guardar(mesa.conCapacidad(command.capacidad())));
    }
}
