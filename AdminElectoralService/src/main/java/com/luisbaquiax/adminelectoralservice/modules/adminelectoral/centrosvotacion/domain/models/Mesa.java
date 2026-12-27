package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.exceptions.NoCapacityException;
/** La ocupación nunca es negativa ni supera la capacidad. */
public record Mesa(Long id, long centroId, String codigo, int capacidad, int ocupados) {

    public Mesa {
        if (ocupados < 0 || ocupados > capacidad)
            throw new IllegalArgumentException("La ocupación no cabe en la capacidad de la mesa.");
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
