package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.crear.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Territorio;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.readmodel.CentroConOcupacion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

/** Parte transaccional de la creación, con el municipio ya validado. */
@Component
@RequiredArgsConstructor
public class CrearCentroTransaccion {

    private final IEleccionRepository elecciones;
    private final ICentroRepository centros;
    private final Clock reloj;

    /** El bloqueo exclusivo impide cambiar la estructura mientras se cambia el estado. */
    @Transactional
    public CrearCentroResult registrar(CrearCentroCommand command, Territorio territorio) {
        Eleccion eleccion = elecciones.bloquear(command.eleccion())
                .orElseThrow(ElectionNotFoundException::new);
        eleccion.exigirConfiguracion();
        Centro centro = centros.guardar(new Centro(
                null,
                eleccion.id(),
                command.codigo(),
                command.nombre(),
                command.direccion(),
                territorio,
                reloj.instant()));
        return CrearCentroResult.desde(new CentroConOcupacion(centro, 0, 0, 0));
    }
}
