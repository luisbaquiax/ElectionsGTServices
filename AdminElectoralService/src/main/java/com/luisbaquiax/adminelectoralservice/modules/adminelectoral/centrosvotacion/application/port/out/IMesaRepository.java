package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Mesa;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;

import java.util.Optional;

public interface IMesaRepository {

    Optional<Mesa> buscar(long centroId, String codigo);

    Pagina<Mesa> listar(long centroId, SolicitudPagina solicitud);

    /** La mesa del municipio con más lugares libres y, en empate, la de menor id. */
    Optional<Long> buscarConMasLugares(long eleccionId, String municipio);

    Optional<Mesa> buscarPorId(long id);

    /** Bloqueo exclusivo: nadie más cambia su ocupación hasta que termine la transacción. */
    Optional<Mesa> bloquear(long id);

    /** Lanza {@code TableCodeTakenException} si el código se repite en el centro. */
    Mesa guardar(Mesa mesa);

    void eliminar(long id);
}
