package com.luisbaquiax.padronservice.modules.padron.application.port.out;

import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.AlreadyRegisteredToVoteException;
import com.luisbaquiax.padronservice.modules.padron.domain.models.Empadronamiento;
import com.luisbaquiax.padronservice.modules.shared.Cui;
import com.luisbaquiax.padronservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.padronservice.modules.shared.application.api.pagination.SolicitudPagina;

import java.util.Optional;

public interface IPadronRepository {

    boolean existe(long eleccionId, Cui ciudadano);

    Optional<Empadronamiento> buscar(long eleccionId, Cui ciudadano);

    Pagina<Empadronamiento> listar(
            long eleccionId,
            FiltroPadron filtro,
            SolicitudPagina solicitud);

    /** Lanza {@code AlreadyRegisteredToVoteException} si ya está empadronado. */
    Empadronamiento guardar(Empadronamiento empadronamiento);
}
