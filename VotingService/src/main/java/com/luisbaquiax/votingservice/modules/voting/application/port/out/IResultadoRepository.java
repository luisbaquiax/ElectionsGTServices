package com.luisbaquiax.votingservice.modules.voting.application.port.out;

import com.luisbaquiax.votingservice.modules.voting.domain.models.Conteo;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Publicacion;

import java.util.List;
import java.util.Optional;

public interface IResultadoRepository {

    Optional<Publicacion> buscar(long eleccionId);

    /** Impide otra publicación hasta que termine la transacción. */
    Optional<Publicacion> bloquear(long eleccionId);

    void guardarEscrutinio(Publicacion publicacion, List<Conteo> conteos);

    void actualizar(Publicacion publicacion);

    /** Por cargo, nivel y territorio; en cada ámbito, de más a menos votos. */
    List<Conteo> listar(long eleccionId, FiltroResultados filtro);
}
