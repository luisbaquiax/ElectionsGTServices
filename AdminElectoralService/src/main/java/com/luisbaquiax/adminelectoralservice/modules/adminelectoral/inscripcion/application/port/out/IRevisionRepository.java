package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Revision;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/** Historial de partidos y candidaturas. Solo se agregan entradas. */
public interface IRevisionRepository {

    void agregar(TipoTramite tramite, long solicitudId, Revision revision);

    /** Historial por id de solicitud, de la entrada más antigua a la más reciente. */
    Map<Long, List<Revision>> buscar(TipoTramite tramite, Collection<Long> solicitudes);
}
