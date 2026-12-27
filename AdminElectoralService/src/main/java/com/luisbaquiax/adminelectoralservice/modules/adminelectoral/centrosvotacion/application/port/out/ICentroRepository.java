package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.port.out;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Territorio;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.application.readmodel.CentroConOcupacion;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ICentroRepository {

    Optional<Centro> buscar(long eleccionId, String codigo);

    Optional<CentroConOcupacion> buscarConOcupacion(long eleccionId, String codigo);

    Pagina<CentroConOcupacion> listar(long eleccionId, SolicitudPagina solicitud);

    Optional<Centro> buscarPorId(long id);

    boolean hayOtroEnMunicipio(Centro centro);

    Set<String> municipiosConCentros(long eleccionId);

    /** Los municipios con centros, una vez cada uno y con sus nombres. */
    List<Territorio> territorios(long eleccionId);

    List<String> codigosSinMesas(long eleccionId);

    /** Lanza {@code CenterCodeTakenException} si el código se repite en la elección. */
    Centro guardar(Centro centro);

    /** Elimina también sus mesas. */
    void eliminar(long id);
}
