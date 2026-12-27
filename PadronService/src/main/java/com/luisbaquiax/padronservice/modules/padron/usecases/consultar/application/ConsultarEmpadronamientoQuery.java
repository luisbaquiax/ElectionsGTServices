package com.luisbaquiax.padronservice.modules.padron.usecases.consultar.application;

import com.luisbaquiax.padronservice.modules.shared.Cui;

public record ConsultarEmpadronamientoQuery(String eleccion, Cui ciudadano) {
}
