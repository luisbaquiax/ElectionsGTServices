package com.luisbaquiax.padronservice.modules.padron.domain.models;

/**
 * Por qué no se completó una SAGA. No lleva datos personales.
 *
 * @param codigo código estable, por ejemplo {@code sin-cupo}
 */
public record Fallo(String codigo, String motivo) {

    /** El servicio se detuvo o la solicitud tardó más que el margen. */
    public static Fallo interrumpida() {
        return new Fallo("solicitud-interrumpida", "La solicitud se interrumpió.");
    }
}
