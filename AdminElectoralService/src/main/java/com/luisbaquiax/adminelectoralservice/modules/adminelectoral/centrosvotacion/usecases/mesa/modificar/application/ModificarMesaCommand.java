package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.modificar.application;

/** Solo cambia la capacidad. */
public record ModificarMesaCommand(String eleccion, String centro, String codigo, int capacidad) {
}
