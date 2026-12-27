package com.luisbaquiax.padronservice.modules.padron.domain.models;

public enum EstadoSaga {

    /** En curso; el lugar puede estar reservado. */
    INICIADA,
    /** Falló o quedó incierta la reserva; falta confirmar que el lugar se liberó. */
    COMPENSANDO,
    /** Reserva y padrón vigentes. */
    COMPLETADA,
    /** El lugar quedó liberado. */
    COMPENSADA,
    /** Terminó sin ningún lugar reservado: no hay nada que compensar. */
    FALLIDA;

    public boolean esFinal() {
        return this != INICIADA && this != COMPENSANDO;
    }
}
