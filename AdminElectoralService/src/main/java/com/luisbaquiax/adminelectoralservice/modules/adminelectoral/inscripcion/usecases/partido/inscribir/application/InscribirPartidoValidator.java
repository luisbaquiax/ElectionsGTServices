package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.inscribir.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.validators.ReglaNombrePartidoUnico;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.validators.ReglaPlazoPartidos;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.validators.ReglaRepresentanteUnico;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Reglas que debe cumplir una inscripción de partido, en el orden en que se comprueban. */
@Component
@RequiredArgsConstructor
public class InscribirPartidoValidator {

    private final ReglaPlazoPartidos plazo;
    private final ReglaRepresentanteUnico representanteUnico;
    private final ReglaNombrePartidoUnico nombreUnico;

    public void validar(Eleccion eleccion, InscribirPartidoCommand command) {
        plazo.validar(eleccion);
        representanteUnico.validar(eleccion.id(), null, command.solicitante().cui());
        nombreUnico.validar(eleccion.id(), null, command.nombre(), command.siglas());
    }
}
