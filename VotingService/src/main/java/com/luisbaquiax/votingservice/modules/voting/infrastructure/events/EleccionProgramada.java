package com.luisbaquiax.votingservice.modules.voting.infrastructure.events;

import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Cargo;

import java.time.Instant;
import java.util.List;

/** La publica AdminElectoralService. Solo declara los campos que se usan aquí. */
record EleccionProgramada(
        long eleccionId,
        String codigo,
        String nombre,
        Instant inicioJornada,
        Instant cierreJornada,
        List<Candidatura> candidaturas,
        List<MunicipioConCentros> municipios) {

    static final TipoEvento<EleccionProgramada> TIPO = new TipoEvento<>(
            "EleccionProgramada",
            1,
            "adminelectoral.eleccion.programada",
            EleccionProgramada.class);

    /** @param municipio nulo en PRESIDENCIA */
    record Candidatura(
            long id,
            Cargo cargo,
            String municipio,
            String nombre,
            String partido,
            String siglas,
            long fotografiaId) {
    }

    record MunicipioConCentros(
            String codigo,
            String nombre,
            String departamento,
            String nombreDepartamento) {
    }
}
