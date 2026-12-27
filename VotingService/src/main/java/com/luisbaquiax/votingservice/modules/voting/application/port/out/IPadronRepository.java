package com.luisbaquiax.votingservice.modules.voting.application.port.out;

import com.luisbaquiax.votingservice.modules.shared.Cui;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EmpadronadosMunicipio;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Votante;

import java.util.List;
import java.util.Optional;

/** Copia local del padrón. Permite votar aunque PadronService no responda. */
public interface IPadronRepository {

    /** Vacío significa que el ciudadano no está empadronado en la elección. */
    Optional<Votante> buscar(long eleccionId, Cui ciudadano);

    /**
     * Un elemento por municipio con centros, aunque no tenga empadronados. Los totales por
     * departamento y país son la suma de estos.
     */
    List<EmpadronadosMunicipio> contarPorMunicipio(long eleccionId);

    /** Si ya está empadronado, no cambia nada. No exige que la elección exista todavía. */
    void registrar(long eleccionId, Votante votante);
}
