package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.port.out;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.readmodel.CandidaturaInscrita;
import java.util.List;
import java.util.Set;

/** Lecturas de candidaturas que necesitan la elección y sus centros. */
public interface ICandidaturaConsulta {

    boolean hayPresidencialAprobada(long eleccionId);

    Set<String> municipiosConAlcaldiaAprobada(long eleccionId);

    /** Activa significa no rechazada. */
    boolean hayAlcaldiaActiva(long eleccionId, String municipio);

    /** Con su partido, en el orden en que se inscribieron. */
    List<CandidaturaInscrita> listarAprobadas(long eleccionId);
}
