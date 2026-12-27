package com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** Parámetros {@code pagina} y {@code tamano} de un listado, con valores por defecto. */
public record SolicitudPagina(
        @Min(value = 0, message = "La página no puede ser negativa.")
        @Max(value = 100_000, message = "La página es demasiado alta.")
        Integer pagina,

        @Min(value = 1, message = "El tamaño debe ser mayor que cero.")
        @Max(value = 100, message = "El tamaño máximo es 100.")
        Integer tamano) {

    public SolicitudPagina {
        pagina = pagina == null ? 0 : pagina;
        tamano = tamano == null ? 20 : tamano;
    }
}
