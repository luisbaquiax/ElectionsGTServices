package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.validators;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Eleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;

/** La elección está en configuración y dentro del plazo de partidos. */
@Component
@RequiredArgsConstructor
public class ReglaPlazoPartidos {

    private final Clock reloj;

    public void validar(Eleccion eleccion) {
        eleccion.exigirInscripcionPartidos(reloj.instant());
    }
}
