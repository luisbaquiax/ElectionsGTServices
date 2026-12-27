package com.luisbaquiax.adminelectoralservice.modules.adminelectoral;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.models.Calendario;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.crear.application.CrearEleccionCommand;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;

/** Datos comunes de las pruebas del módulo. Limpia y siembra directamente en la base. */
public final class DatosElectorales {

    public static final String CODIGO = "EG-PRUEBA";
    public static final Instant LIMITE_PARTIDOS = Instant.parse("2027-02-01T06:00:00Z");
    public static final Instant LIMITE_CANDIDATURAS = Instant.parse("2027-03-01T06:00:00Z");
    public static final Instant LIMITE_EMPADRONAMIENTO = Instant.parse("2027-05-01T06:00:00Z");
    public static final Instant INICIO = Instant.parse("2027-06-27T13:00:00Z");
    public static final Instant CIERRE = Instant.parse("2027-06-28T00:00:00Z");

    private DatosElectorales() {
    }

    /** Comando para crear una elección con el calendario de prueba. */
    public static CrearEleccionCommand crearEleccion(String codigo) {
        return new CrearEleccionCommand(
                codigo,
                "Elección",
                LIMITE_PARTIDOS,
                LIMITE_CANDIDATURAS,
                LIMITE_EMPADRONAMIENTO,
                INICIO,
                CIERRE);
    }

    public static Calendario calendario() {
        return new Calendario(
                LIMITE_PARTIDOS,
                LIMITE_CANDIDATURAS,
                LIMITE_EMPADRONAMIENTO,
                INICIO,
                CIERRE);
    }

    static void limpiar(JdbcTemplate jdbc) {
        jdbc.execute("""
                truncate adminelectoral.election, adminelectoral.polling_center,
                    adminelectoral.party, adminelectoral.candidacy cascade
                """);
        jdbc.execute("delete from shared.outbox_event");
    }

    /** Crea una candidatura, y su partido si hace falta. Municipio nulo: presidencia. */
    static void candidatura(JdbcTemplate jdbc, String municipio, String estado) {
        jdbc.update("""
                insert into adminelectoral.party
                    (election_id, name, acronym, phone, representative_cui,
                     logo_file_id, documentation_file_id, status)
                select id, 'Partido', 'PAR', '55500001', '1000000000101', 1, 2, 'APROBADO'
                from adminelectoral.election where code = ?
                on conflict do nothing
                """, CODIGO);
        jdbc.update("""
                insert into adminelectoral.candidacy
                    (election_id, party_id, citizen_cui, candidate_name, position,
                     municipality_code, photo_file_id, legal_document_file_id, status)
                select p.election_id, p.id, '2' || lpad(coalesce(m.codigo, '0'), 12, '0'),
                       'Candidato de prueba',
                       case when m.codigo is null then 'PRESIDENCIA' else 'ALCALDIA' end,
                       m.codigo, 3, 4, ?
                from adminelectoral.party p cross join (select cast(? as varchar) as codigo) m
                """, estado, municipio);
    }
}
