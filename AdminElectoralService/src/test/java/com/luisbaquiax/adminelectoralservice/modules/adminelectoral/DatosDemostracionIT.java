package com.luisbaquiax.adminelectoralservice.modules.adminelectoral;

import com.luisbaquiax.adminelectoralservice.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Comprueba que los datos de demostración cumplen las cantidades y reglas del enunciado. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "app.seguridad.jwt.secreto=secreto-solo-para-pruebas-de-32-bytes"
})
@AutoConfigureMockMvc
@ActiveProfiles("demo-datos")
class DatosDemostracionIT {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private MockMvc mockMvc;

    @Test
    void cumpleLasCantidadesMinimas() {
        assertThat(contar("adminelectoral.party where status = 'APROBADO'"))
                .isGreaterThanOrEqualTo(3);
        assertThat(contar("(select distinct department_code from adminelectoral.polling_center) d"))
                .isGreaterThanOrEqualTo(2);
        assertThat(contar("(select distinct municipality_code from adminelectoral.polling_center) m"))
                .isGreaterThanOrEqualTo(3);
        assertThat(contar("adminelectoral.polling_center")).isGreaterThanOrEqualTo(6);
        assertThat(contar("adminelectoral.polling_table")).isGreaterThanOrEqualTo(12);
        assertThat(contar("shared.outbox_event")).isZero();
    }

    @ParameterizedTest
    @CsvSource({"PENDIENTE", "OBSERVADO", "RECHAZADO"})
    void incluyeSolicitudesSinAprobar(String estado) {
        assertThat(contar("adminelectoral.party where status = '" + estado + "'")).isPositive();
        assertThat(contar("adminelectoral.candidacy where status = '" + estado + "'")).isPositive();
    }

    @Test
    void laEleccionEstaAbiertaYEnHorario() {
        assertThat(contar("""
                adminelectoral.election
                where status = 'ABIERTA' and now() between voting_start and voting_end
                """)).isEqualTo(1);
    }

    @Test
    void cadaMunicipioConCentrosTieneAlcaldiaAprobada() {
        assertThat(contar("""
                adminelectoral.polling_center pc
                where not exists (
                    select 1 from adminelectoral.candidacy c
                    where c.election_id = pc.election_id and c.status = 'APROBADO'
                      and c.position = 'ALCALDIA'
                      and c.municipality_code = pc.municipality_code)
                """)).isZero();
    }

    @Test
    void lasMesasEstanOcupadasPorSusReservas() {
        assertThat(contar("adminelectoral.table_reservation where status = 'RESERVADA'"))
                .isEqualTo(50);
        assertThat(contar("""
                adminelectoral.polling_table t
                where t.occupied <> (
                    select count(*) from adminelectoral.table_reservation r
                    where r.table_id = t.id and r.status = 'RESERVADA')
                """)).isZero();
    }

    @Test
    void ningunRepresentanteEsCandidatoDeSuPartido() {
        assertThat(contar("""
                adminelectoral.candidacy c
                join adminelectoral.party p on p.id = c.party_id
                where c.citizen_cui = p.representative_cui or p.status <> 'APROBADO'
                """)).isZero();
    }

    @Test
    void elHistorialTerminaEnElEstadoActual() {
        assertThat(contar("""
                (select distinct on (party_id, candidacy_id) party_id, candidacy_id, new_status
                 from adminelectoral.review_history
                 order by party_id, candidacy_id, acted_at desc) h
                left join adminelectoral.party p on p.id = h.party_id
                left join adminelectoral.candidacy c on c.id = h.candidacy_id
                where h.new_status = coalesce(p.status, c.status)
                """)).isEqualTo(contar("adminelectoral.party") + contar("adminelectoral.candidacy"));
    }

    @Test
    void soloSonPublicosLosLogotiposYFotografiasAprobados() {
        assertThat(contar("files.stored_file")).isEqualTo(168);
        assertThat(contar("""
                files.stored_file f
                left join adminelectoral.party p on p.logo_file_id = f.id
                left join adminelectoral.candidacy c on c.photo_file_id = f.id
                where (f.visibility = 'PUBLIC')
                      <> (coalesce(p.status, c.status, 'PRIVADO') = 'APROBADO')
                """)).isZero();
    }

    @Test
    void lasCandidaturasAprobadasSeConsultanConSuNombre() throws Exception {
        mockMvc.perform(get("/api/v1/elecciones/EG-2027/candidaturas?cargo=PRESIDENCIA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.contenido[0].nombre").isNotEmpty())
                .andExpect(jsonPath("$.contenido[0].cui").doesNotExist());
    }

    private int contar(String origen) {
        return jdbcTemplate.queryForObject("select count(*) from " + origen, Integer.class);
    }
}
