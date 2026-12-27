package com.luisbaquiax.padronservice.modules.padron.domain.models;

import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.DeadlineExpiredException;

import java.time.Instant;

/**
 * Copia local de una elección programada. Que exista habilita el empadronamiento hasta su límite;
 * AdminElectoralService vuelve a comprobar el estado al reservar.
 *
 * @param id el de AdminElectoralService
 */
public record EleccionReferencia(
        long id,
        String codigo,
        String nombre,
        Instant limiteEmpadronamiento,
        Instant inicioJornada) {

    public void exigirEmpadronamiento(Instant ahora) {
        if (!ahora.isBefore(limiteEmpadronamiento))
            throw new DeadlineExpiredException();
    }
}
