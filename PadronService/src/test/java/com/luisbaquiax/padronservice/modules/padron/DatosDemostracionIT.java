package com.luisbaquiax.padronservice.modules.padron;

import com.luisbaquiax.padronservice.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/** Comprueba el padrón y las SAGA de los datos de demostración. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "app.seguridad.jwt.secreto=secreto-solo-para-pruebas-de-32-bytes"
})
@ActiveProfiles("demo-datos")
class DatosDemostracionIT {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void cadaEmpadronadoTieneSuSagaCompletada() {
        assertThat(contar("padron.voter_registration")).isEqualTo(50);
        assertThat(contar("""
                padron.voter_registration v
                join padron.registration_saga s on s.id = v.saga_id
                where s.status = 'COMPLETADA' and s.table_id = v.table_id
                  and s.citizen_cui = v.citizen_cui
                  and (select count(*) from padron.registration_saga_step p
                       where p.saga_id = s.id and p.outcome = 'EXITOSO') = 5
                """)).isEqualTo(50);
        assertThat(contar("padron.outbox_event")).isZero();
    }

    @Test
    void incluyeUnaSagaCompensadaYUnaFallidaYNingunaEnCurso() {
        assertThat(contar("padron.registration_saga where status = 'COMPENSADA'")).isEqualTo(1);
        assertThat(contar("padron.registration_saga where status = 'FALLIDA'")).isEqualTo(1);
        assertThat(contar("padron.registration_saga")).isEqualTo(52);
    }

    @Test
    void elPlazoDeEmpadronamientoYaVencio() {
        assertThat(contar("padron.election_ref where voter_registration_deadline < now()"))
                .isEqualTo(1);
    }

    private int contar(String origen) {
        return jdbcTemplate.queryForObject("select count(*) from " + origen, Integer.class);
    }
}
