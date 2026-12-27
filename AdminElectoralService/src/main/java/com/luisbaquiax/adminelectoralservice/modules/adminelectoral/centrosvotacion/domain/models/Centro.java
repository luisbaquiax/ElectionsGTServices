package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models;

import java.time.Instant;

public record Centro(
        Long id,
        long eleccionId,
        String codigo,
        String nombre,
        String direccion,
        Territorio territorio,
        Instant creadoEn) {

    public Centro {
        nombre = nombre.strip();
        direccion = direccion.strip();
    }

    public Centro modificar(
            String nuevoNombre,
            String nuevaDireccion,
            Territorio nuevoTerritorio) {

        return new Centro(
                id,
                eleccionId,
                codigo,
                nuevoNombre,
                nuevaDireccion,
                nuevoTerritorio,
                creadoEn);
    }

    public String departamento() {
        return territorio.departamento();
    }

    public String municipio() {
        return territorio.municipio();
    }
}
