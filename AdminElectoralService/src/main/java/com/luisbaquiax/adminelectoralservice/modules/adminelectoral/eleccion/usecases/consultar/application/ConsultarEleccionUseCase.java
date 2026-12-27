package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.consultar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConsultarEleccionUseCase {

    private final IEleccionRepository elecciones;

    @Transactional(readOnly = true)
    public ConsultarEleccionResult ejecutar(ConsultarEleccionQuery query) {
        return elecciones.buscar(query.codigo())
                .map(ConsultarEleccionResult::desde)
                .orElseThrow(ElectionNotFoundException::new);
    }
}
