package com.luisbaquiax.padronservice.modules.padron.usecases.empadronar.application;

import com.luisbaquiax.padronservice.modules.shared.Cui;

/** El ciudadano autenticado, según su token. */
public record EmpadronarCommand(String eleccion, Cui ciudadano) {
}
