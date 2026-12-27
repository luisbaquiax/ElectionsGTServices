package com.luisbaquiax.votingservice.modules.voting;

import com.luisbaquiax.votingservice.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/** Comprueba las copias locales y los votos de los datos de demostración. */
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
    void cargaTreintaPapeletasYVeinteCiudadanosSinVotar() {
        assertThat(contar("voting.voter_ref")).isEqualTo(50);
        assertThat(contar("voting.participation")).isEqualTo(30);
        assertThat(contar("voting.ballot")).isEqualTo(30);
        assertThat(contar("""
                voting.election_ref
                where status = 'ABIERTA' and now() between voting_start and voting_end
                """)).isEqualTo(1);
    }

    @Test
    void lasPapeletasCoincidenConLaParticipacionPorMunicipio() {
        assertThat(contar("""
                (select municipality_code, count(*) n from voting.ballot group by 1) b
                full join (
                    select v.municipality_code, count(*) n
                    from voting.participation p
                    join voting.voter_ref v
                      on v.election_id = p.election_id and v.citizen_cui = p.citizen_cui
                    group by 1) p using (municipality_code)
                where b.n is distinct from p.n
                """)).isZero();
    }

    @Test
    void cadaPapeletaEligeUnaOpcionValidaPorCargo() {
        assertThat(contar("voting.ballot_selection")).isEqualTo(2 * contar("voting.ballot"));
        assertThat(contar("""
                voting.ballot_selection s
                join voting.ballot b on b.id = s.ballot_id
                left join voting.candidacy_ref c on c.candidacy_id = s.candidacy_id
                where not s.is_blank
                  and (c.position is distinct from s.position
                       or c.municipality_code <> b.municipality_code)
                """)).isZero();
        assertThat(contar("voting.ballot_selection where is_blank")).isPositive();
    }

    @Test
    void cadaMunicipioConVotantesTieneAlcaldiaYNombre() {
        assertThat(contar("""
                voting.voter_ref v
                where not exists (select 1 from voting.municipality_ref m
                                  where m.municipality_code = v.municipality_code)
                   or not exists (select 1 from voting.candidacy_ref c
                                  where c.position = 'ALCALDIA'
                                    and c.municipality_code = v.municipality_code)
                """)).isZero();
    }

    private int contar(String origen) {
        return jdbcTemplate.queryForObject("select count(*) from " + origen, Integer.class);
    }
}
