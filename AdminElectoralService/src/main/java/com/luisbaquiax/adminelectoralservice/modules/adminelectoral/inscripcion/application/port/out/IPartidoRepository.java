package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface IPartidoRepository {

    Optional<Partido> buscar(long id);

    List<Partido> buscarTodos(Collection<Long> ids);

    /** El partido no rechazado que representa el ciudadano en la elección. */
    Optional<Partido> buscarActivoDe(long eleccionId, Cui representante);

    /** Sin distinguir mayúsculas ni espacios en los extremos. */
    List<Partido> buscarActivosConNombreOSiglas(long eleccionId, String nombre, String siglas);

    Pagina<Partido> listar(FiltroPartidos filtro, SolicitudPagina solicitud);

    /** Lanza la excepción del dato único repetido o {@code StaleRequestVersionException}. */
    Partido guardar(Partido partido);
}
