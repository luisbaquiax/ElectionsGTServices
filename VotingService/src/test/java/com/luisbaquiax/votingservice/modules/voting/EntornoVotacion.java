package com.luisbaquiax.votingservice.modules.voting;

import com.luisbaquiax.votingservice.TestcontainersConfiguration;
import com.luisbaquiax.votingservice.modules.voting.usecases.escrutar.application.EscrutarEleccionCommand;
import com.luisbaquiax.votingservice.modules.voting.usecases.escrutar.application.EscrutarEleccionUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.support.TransactionTemplate;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Elección ABIERTA con PostgreSQL real. ANA y LUIS votan en 0101 y EVA en 0901; hay dos
 * candidaturas a presidencia y una a cada alcaldía.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "app.seguridad.jwt.secreto=secreto-solo-para-pruebas-de-32-bytes"
})
@AutoConfigureMockMvc
abstract class EntornoVotacion {

    static final String ELECCION = "/api/v1/elecciones/EG-PRUEBA";
    static final String VOTOS = ELECCION + "/votos";
    static final String ANA = "1000000000101";
    static final String LUIS = "1000000000202";
    static final String EVA = "1000000000909";
    static final String EN_BLANCO = """
            {"selecciones":[{"cargo":"PRESIDENCIA","votoEnBlanco":true},
                            {"cargo":"ALCALDIA","votoEnBlanco":true}]}
            """;

    @Autowired
    MockMvc mockMvc;
    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    EscrutarEleccionUseCase escrutarEleccion;
    @Autowired
    TransactionTemplate transaccion;

    @BeforeEach
    void abrirEleccion() {
        jdbc.execute("""
                truncate voting.election_ref, voting.municipality_ref, voting.candidacy_ref,
                    voting.voter_ref, voting.participation, voting.ballot,
                    voting.result_publication, voting.outbox_event, voting.processed_event cascade
                """);
        jdbc.update("""
                insert into voting.election_ref
                    (election_id, code, name, status, voting_start, voting_end)
                values (1, 'EG-PRUEBA', 'Elección', 'ABIERTA',
                        now() - interval '1 hour', now() + interval '1 hour')
                """);
        jdbc.update("""
                insert into voting.municipality_ref
                    (election_id, municipality_code, municipality_name, department_code,
                     department_name)
                values (1, '0101', 'Mixco', '01', 'Guatemala'),
                       (1, '0901', 'Salcajá', '09', 'Quetzaltenango')
                """);
        jdbc.update("""
                insert into voting.voter_ref (election_id, citizen_cui, table_id, municipality_code)
                values (1, ?, 11, '0101'), (1, ?, 11, '0101'), (1, ?, 12, '0901')
                """, ANA, LUIS, EVA);
        jdbc.update("""
                insert into voting.candidacy_ref
                    (candidacy_id, election_id, position, municipality_code, candidate_name,
                     party_name, party_acronym, photo_file_id)
                values (21, 1, 'PRESIDENCIA', null, 'Candidato A', 'Partido A', 'AAA', 3),
                       (22, 1, 'PRESIDENCIA', null, 'Candidato B', 'Partido B', 'BBB', 3),
                       (23, 1, 'ALCALDIA', '0101', 'Candidato C', 'Partido A', 'AAA', 3),
                       (24, 1, 'ALCALDIA', '0901', 'Candidato D', 'Partido A', 'AAA', 3)
                """);
    }

    long candidaturaDe(String siglas, String municipio) {
        return jdbc.queryForObject("""
                select candidacy_id from voting.candidacy_ref
                where party_acronym = ? and municipality_code is not distinct from ?
                """, Long.class, siglas, municipio);
    }

    static String voto(long presidencia, long alcaldia) {
        return """
                {"selecciones":[{"cargo":"PRESIDENCIA","candidaturaId":%d},
                                {"cargo":"ALCALDIA","candidaturaId":%d}]}
                """.formatted(presidencia, alcaldia);
    }

    ResultActions votar(String cui, String cuerpo) throws Exception {
        return mockMvc.perform(post(VOTOS)
                .contentType(MediaType.APPLICATION_JSON)
                .content(cuerpo)
                .with(ciudadano(cui)));
    }

    ResultActions consultar(String ruta, RequestPostProcessor quien) throws Exception {
        return mockMvc.perform(get(ruta).with(quien));
    }

    /** Adelanta el cierre programado, no el estado. */
    void terminarJornada() {
        jdbc.update("update voting.election_ref set voting_end = now() - interval '1 second'");
    }

    /** Lo mismo que hace el consumidor de EleccionCerrada, en su transacción. */
    void cerrar() {
        transaccion.executeWithoutResult(estado ->
                escrutarEleccion.ejecutar(new EscrutarEleccionCommand(1)));
    }

    ResultActions publicar(String estado) throws Exception {
        return mockMvc.perform(post(ELECCION + "/resultados/publicaciones")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"estado\":\"" + estado + "\"}")
                .with(administrador()));
    }

    String estadoDeLaEleccion() {
        return jdbc.queryForObject("select status from voting.election_ref", String.class);
    }

    static RequestPostProcessor ciudadano(String cui) {
        return jwt()
                .jwt(token -> token.subject(cui.substring(10)).claim("cui", cui))
                .authorities(new SimpleGrantedAuthority("ROLE_CIUDADANO"));
    }

    static RequestPostProcessor administrador() {
        return jwt()
                .jwt(token -> token.subject("2"))
                .authorities(new SimpleGrantedAuthority("ROLE_ADMINISTRADOR_ELECTORAL"));
    }

    static void error(ResultActions respuesta, int http, String codigo) throws Exception {
        respuesta.andExpect(status().is(http)).andExpect(jsonPath("$.codigo").value(codigo));
    }

    long contar(String origen) {
        return jdbc.queryForObject("select count(*) from " + origen, Long.class);
    }
}
