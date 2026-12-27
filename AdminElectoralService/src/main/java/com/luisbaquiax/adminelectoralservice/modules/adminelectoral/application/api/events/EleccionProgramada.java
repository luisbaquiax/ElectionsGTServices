package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events;

import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;

import java.time.Instant;
import java.util.List;

/**
 * Se guarda en el outbox dentro de la transacción que programa la elección. Lleva todo lo que
 * los demás servicios necesitan de ella: desde aquí el calendario, los centros y las
 * candidaturas ya no cambian.
 *
 * @param candidaturas solo las aprobadas
 * @param municipios   los que tienen centros de votación
 */
public record EleccionProgramada(
        long eleccionId,
        String codigo,
        String nombre,
        Instant limiteEmpadronamiento,
        Instant inicioJornada,
        Instant cierreJornada,
        List<CandidaturaAprobada> candidaturas,
        List<Municipio> municipios) {

    public static final TipoEvento<EleccionProgramada> TIPO = new TipoEvento<>(
            "EleccionProgramada",
            1,
            "adminelectoral.eleccion.programada",
            EleccionProgramada.class);

    /** @param municipio código de RENAP; nulo para presidencia */
    public record CandidaturaAprobada(
            long id,
            Cargo cargo,
            String municipio,
            String nombre,
            String partido,
            String siglas,
            long fotografiaId) {
    }

    public record Municipio(
            String codigo,
            String nombre,
            String departamento,
            String nombreDepartamento) {
    }
}
