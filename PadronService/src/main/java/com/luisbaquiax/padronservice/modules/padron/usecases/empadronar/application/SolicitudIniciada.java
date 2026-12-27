package com.luisbaquiax.padronservice.modules.padron.usecases.empadronar.application;

import com.luisbaquiax.padronservice.modules.padron.domain.models.EleccionReferencia;
import com.luisbaquiax.padronservice.modules.shared.Cui;

import java.util.UUID;

/** Lo que necesitan los pasos siguientes de la SAGA recién iniciada. */
record SolicitudIniciada(UUID sagaId, EleccionReferencia eleccion, Cui ciudadano) {
}
