package com.luisbaquiax.padronservice.modules.padron.infrastructure.http;

/** Solo los campos que se usan aquí. */
record ReservaResponse(
        Long mesaId,
        String mesa,
        String centro,
        String nombreCentro,
        String direccion) {

    boolean completa() {
        return mesaId != null
                && mesa != null
                && centro != null
                && nombreCentro != null
                && direccion != null;
    }
}
