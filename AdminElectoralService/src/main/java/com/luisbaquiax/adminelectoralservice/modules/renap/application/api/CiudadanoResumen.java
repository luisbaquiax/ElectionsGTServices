package com.luisbaquiax.adminelectoralservice.modules.renap.application.api;

import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;

import java.time.LocalDate;

public record CiudadanoResumen(
        Cui cui,
        String nombres,
        String apellidos,
        LocalDate fechaNacimiento,
        String codigoDepartamento,
        String codigoMunicipio,
        boolean habilitado) {

    /** Omite los datos personales para que no lleguen a los logs. */
    @Override
    public String toString() {
        return "CiudadanoResumen[cui=" + cui + ", habilitado=" + habilitado + "]";
    }
}
