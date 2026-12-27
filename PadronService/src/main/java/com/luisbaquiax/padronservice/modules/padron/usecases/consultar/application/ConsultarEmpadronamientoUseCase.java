package com.luisbaquiax.padronservice.modules.padron.usecases.consultar.application;

import com.luisbaquiax.padronservice.modules.padron.application.port.out.IEleccionRepository;
import com.luisbaquiax.padronservice.modules.padron.application.port.out.IPadronRepository;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.RegistrationNotFoundException;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EleccionReferencia;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** El centro y la mesa asignados al ciudadano. */
@Service
@RequiredArgsConstructor
public class ConsultarEmpadronamientoUseCase {

    private final IEleccionRepository elecciones;
    private final IPadronRepository padron;

    @Transactional(readOnly = true)
    public ConsultarEmpadronamientoResult ejecutar(ConsultarEmpadronamientoQuery query) {
        EleccionReferencia eleccion = elecciones.buscar(query.eleccion())
                .orElseThrow(ElectionNotFoundException::new);
        return padron.buscar(eleccion.id(), query.ciudadano())
                .map(ConsultarEmpadronamientoResult::desde)
                .orElseThrow(RegistrationNotFoundException::new);
    }
}
