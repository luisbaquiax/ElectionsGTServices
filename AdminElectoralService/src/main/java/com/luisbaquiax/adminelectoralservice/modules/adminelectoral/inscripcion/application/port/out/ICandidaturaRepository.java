package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Candidatura;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;

import java.util.Optional;

public interface ICandidaturaRepository {

    Optional<Candidatura> buscar(long id);

    /** La candidatura no rechazada del ciudadano en la elección. */
    Optional<Candidatura> buscarActivaDe(long eleccionId, Cui ciudadano);

    /** La candidatura no rechazada del partido a ese cargo. Municipio nulo: presidencia. */
    Optional<Candidatura> buscarActivaEnCargo(long partidoId, Cargo cargo, String municipio);

    Pagina<Candidatura> listar(FiltroCandidaturas filtro, SolicitudPagina solicitud);

    /** Lanza la excepción del dato único repetido o {@code StaleRequestVersionException}. */
    Candidatura guardar(Candidatura candidatura);
}
