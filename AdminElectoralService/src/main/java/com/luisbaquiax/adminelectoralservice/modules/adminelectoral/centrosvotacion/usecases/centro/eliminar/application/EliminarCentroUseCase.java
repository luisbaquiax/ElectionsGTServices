package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.eliminar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.exceptions.CenterNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Elimina un centro y sus mesas. */
@Service
@RequiredArgsConstructor
public class EliminarCentroUseCase {

    private final IEleccionRepository elecciones;
    private final ICentroRepository centros;
    private final EliminarCentroValidator validator;

    @Transactional
    public void ejecutar(EliminarCentroCommand command) {
        Eleccion eleccion = elecciones.bloquear(command.eleccion())
                .orElseThrow(ElectionNotFoundException::new);
        eleccion.exigirConfiguracion();
        Centro centro = centros.buscar(eleccion.id(), command.centro())
                .orElseThrow(CenterNotFoundException::new);
        validator.validar(centro);
        centros.eliminar(centro.id());
    }
}
