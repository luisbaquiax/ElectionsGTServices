package com.luisbaquiax.votingservice.modules.voting.usecases.helpers;

import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.votingservice.modules.shared.application.api.pagination.SolicitudPagina;

import java.util.List;

/** Pagina listas cortas, limitadas por el número de municipios, que ya están en memoria. */
public final class Paginacion {

    private Paginacion() {
    }

    public static <T> Pagina<T> cortar(List<T> elementos, SolicitudPagina solicitud) {
        List<T> contenido = elementos.stream()
                .skip((long) solicitud.pagina() * solicitud.tamano())
                .limit(solicitud.tamano())
                .toList();
        return new Pagina<>(
                contenido,
                solicitud.pagina(),
                solicitud.tamano(),
                elementos.size());
    }
}
