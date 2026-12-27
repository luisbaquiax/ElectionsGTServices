package com.luisbaquiax.votingservice.modules.voting.application.port.out;

import com.luisbaquiax.votingservice.modules.voting.domain.models.Municipio;

import java.util.List;
import java.util.Map;

/** Municipios con centros de votación en cada elección. */
public interface IMunicipioRepository {

    /** Nombre por código, de los municipios y de sus departamentos. */
    Map<String, String> nombrar(long eleccionId);

    /** Omite los que ya existen. */
    void registrar(long eleccionId, List<Municipio> municipios);
}
