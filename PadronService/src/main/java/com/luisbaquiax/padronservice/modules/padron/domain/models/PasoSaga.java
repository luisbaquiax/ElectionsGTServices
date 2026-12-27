package com.luisbaquiax.padronservice.modules.padron.domain.models;

public enum PasoSaga {

    VALIDAR_SOLICITUD,
    VALIDAR_RENAP,
    RESERVAR_LUGAR,
    REGISTRAR_PADRON,
    CONFIRMAR,
    /** Compensación de {@link #RESERVAR_LUGAR}. */
    LIBERAR_LUGAR
}
