package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.helpers;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.exceptions.CenterNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Localiza el centro cuyas mesas se van a cambiar. */
@Component
@RequiredArgsConstructor
public class UbicacionMesas {

    private final IEleccionRepository elecciones;
    private final ICentroRepository centros;

    /** Bloquea la elección en exclusiva y exige que siga en CONFIGURACION. */
    public Centro bloquearParaCambios(String codigoEleccion, String codigoCentro) {
        Eleccion eleccion = elecciones.bloquear(codigoEleccion)
                .orElseThrow(ElectionNotFoundException::new);
        eleccion.exigirConfiguracion();
        return centros.buscar(eleccion.id(), codigoCentro)
                .orElseThrow(CenterNotFoundException::new);
    }
}
