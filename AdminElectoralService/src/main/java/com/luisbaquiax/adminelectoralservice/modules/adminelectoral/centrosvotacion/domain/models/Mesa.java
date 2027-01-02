package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.exceptions.NoCapacityException;
/** La capacidad es mayor que cero; la ocupación nunca es negativa ni la supera. */
public record Mesa(Long id, long centroId, String codigo, int capacidad, int ocupados) {

    public Mesa {
        if (capacidad < 1)
            throw new IllegalArgumentException("La capacidad de la mesa debe ser mayor que cero.");
        if (ocupados < 0 || ocupados > capacidad)
            throw new IllegalArgumentException("La ocupación no cabe en la capacidad de la mesa.");
    }

    /** Una mesa nueva comienza sin lugares ocupados. */
    public static Mesa nueva(long centroId, String codigo, int capacidad) {
        return new Mesa(null, centroId, codigo, capacidad, 0);
    }

    public int disponibles() {
        return capacidad - ocupados;
    }

    public boolean tieneLugar() {
        return disponibles() > 0;
    }

    /** Un lugar reservado cuenta como ocupado. */
    public Mesa reservarLugar() {
        if (!tieneLugar())
            throw new NoCapacityException();
        return conOcupados(ocupados + 1);
    }

    public Mesa liberarLugar() {
        return conOcupados(ocupados - 1);
    }

    public Mesa conCapacidad(int nuevaCapacidad) {
        return new Mesa(id, centroId, codigo, nuevaCapacidad, ocupados);
    }

    private Mesa conOcupados(int nuevosOcupados) {
        return new Mesa(id, centroId, codigo, capacidad, nuevosOcupados);
    }
}
