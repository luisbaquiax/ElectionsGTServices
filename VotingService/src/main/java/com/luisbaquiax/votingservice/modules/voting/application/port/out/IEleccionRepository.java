package com.luisbaquiax.votingservice.modules.voting.application.port.out;

import com.luisbaquiax.votingservice.modules.voting.domain.models.EleccionReferencia;

import java.util.Optional;

/** Copia local de las elecciones programadas. */
public interface IEleccionRepository {

    Optional<EleccionReferencia> buscar(String codigo);

    /**
     * Impide que la elección cambie de estado hasta que termine la transacción, sin bloquear
     * a los demás votos.
     */
    Optional<EleccionReferencia> bloquearCompartida(String codigo);

    /** Espera a que terminen los votos en curso e impide los siguientes. */
    Optional<EleccionReferencia> bloquear(long id);

    /** Si ya existe, no cambia nada: una elección programada ya no se modifica. */
    void registrar(EleccionReferencia eleccion);

    void actualizarEstado(EleccionReferencia eleccion);
}
