package com.luisbaquiax.padronservice.modules.padron.usecases.registrareleccion.application;

import java.time.Instant;

public record RegistrarEleccionCommand(
        long eleccionId,
        String codigo,
        String nombre,
        Instant limiteEmpadronamiento,
        Instant inicioJornada) {
}
