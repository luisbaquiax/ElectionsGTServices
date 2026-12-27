package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.eliminar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.IMesaRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.exceptions.TableNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Mesa;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.helpers.UbicacionMesas;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Elimina una mesa en CONFIGURACION. */
@Service
@RequiredArgsConstructor
public class EliminarMesaUseCase {

    private final UbicacionMesas ubicacion;
    private final IMesaRepository mesas;

    @Transactional
    public void ejecutar(EliminarMesaCommand command) {
        Centro centro = ubicacion.bloquearParaCambios(command.eleccion(), command.centro());
        Mesa mesa = mesas.buscar(centro.id(), command.mesa())
                .orElseThrow(TableNotFoundException::new);
        mesas.eliminar(mesa.id());
    }
}
