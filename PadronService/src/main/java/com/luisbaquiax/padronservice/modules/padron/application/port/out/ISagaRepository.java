package com.luisbaquiax.padronservice.modules.padron.application.port.out;

import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.RegistrationInProgressException;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EjecucionSaga;
import com.luisbaquiax.padronservice.modules.padron.domain.models.EstadoSaga;
import com.luisbaquiax.padronservice.modules.shared.Cui;
import com.luisbaquiax.padronservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.padronservice.modules.shared.application.api.pagination.SolicitudPagina;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ISagaRepository {

    /** Bloquea la fila hasta que termine la transacción. */
    Optional<EjecucionSaga> bloquear(UUID id);

    /**
     * Bloquea la que lleva más tiempo vencida entre las que no han terminado. Omite las que otra
     * instancia tiene bloqueadas, en lugar de esperarlas.
     */
    Optional<EjecucionSaga> bloquearSiguiente(Instant ahora);

    /** Las más recientes primero. */
    List<EjecucionSaga> listarDelCiudadano(long eleccionId, Cui ciudadano);

    /** Las más recientes primero. Un estado nulo no filtra. */
    Pagina<EjecucionSaga> listar(long eleccionId, EstadoSaga estado, SolicitudPagina solicitud);

    /**
     * Guarda la ejecución y sus pasos nuevos. Lanza {@code RegistrationInProgressException} si el
     * ciudadano tiene otra sin terminar.
     */
    EjecucionSaga guardar(EjecucionSaga saga);
}
