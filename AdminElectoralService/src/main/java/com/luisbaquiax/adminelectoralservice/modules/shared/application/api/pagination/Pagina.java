package com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination;

import java.util.List;
import java.util.function.Function;

/** Página de un listado. La primera página es la 0. */
public record Pagina<T>(List<T> contenido, int pagina, int tamano, long total) {

    public <R> Pagina<R> convertir(Function<T, R> conversion) {
        return new Pagina<>(contenido.stream().map(conversion).toList(), pagina, tamano, total);
    }
}
