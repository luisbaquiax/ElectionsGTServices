package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.corregir.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.services.FlujoRevision;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.validators.ReglaNombrePartidoUnico;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.validators.ReglaPlazoPartidos;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.validators.ReglaRepresentanteUnico;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Reglas que debe cumplir una corrección de partido, en el orden en que se comprueban. */
@Component
@RequiredArgsConstructor
public class CorregirPartidoValidator {

    private final ReglaPlazoPartidos plazo;
    private final ReglaRepresentanteUnico representanteUnico;
    private final ReglaNombrePartidoUnico nombreUnico;

    public void validar(Eleccion eleccion, Partido partido, CorregirPartidoCommand command) {
        plazo.validar(eleccion);
        FlujoRevision.exigirEditable(partido.estado());
        FlujoRevision.exigirVersion(partido.version(), command.version());
        representanteUnico.validar(eleccion.id(), partido.id(), partido.representante());
        nombreUnico.validar(eleccion.id(), partido.id(), command.nombre(), command.siglas());
    }
}
