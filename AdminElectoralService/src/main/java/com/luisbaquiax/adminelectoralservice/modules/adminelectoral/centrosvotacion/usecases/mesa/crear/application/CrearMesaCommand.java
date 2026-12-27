package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.crear.application;

public record CrearMesaCommand(String eleccion, String centro, String codigo, int capacidad) {
}
