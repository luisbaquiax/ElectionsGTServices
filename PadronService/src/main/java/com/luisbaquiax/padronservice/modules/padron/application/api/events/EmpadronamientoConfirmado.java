package com.luisbaquiax.padronservice.modules.padron.application.api.events;

import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;

import java.time.Instant;

/**
 * Se guarda en el outbox en la transacción que completa la SAGA. Lo consumen Notificaciones, para
 * el correo, y Votaciones, para su copia del padrón.
 *
 * @param eleccion  nombre
 * @param ciudadano CUI
 * @param municipio código de RENAP de su residencia
 * @param centro    nombre
 */
public record EmpadronamientoConfirmado(
        long empadronamientoId,
        long eleccionId,
        String eleccion,
        String ciudadano,
        String municipio,
        long mesaId,
        String mesa,
        String centro,
        String direccion,
        Instant registradoEn) {

    public static final TipoEvento<EmpadronamientoConfirmado> TIPO = new TipoEvento<>(
            "EmpadronamientoConfirmado",
            1,
            "padron.empadronamiento.confirmado",
            EmpadronamientoConfirmado.class);
}
