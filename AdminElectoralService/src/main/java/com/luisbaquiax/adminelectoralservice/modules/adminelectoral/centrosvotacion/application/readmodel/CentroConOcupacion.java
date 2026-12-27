package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.readmodel;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;

/** La capacidad del centro es la suma de sus mesas; no se guarda. */
public record CentroConOcupacion(Centro centro, long mesas, long capacidad, long ocupados) {
}
