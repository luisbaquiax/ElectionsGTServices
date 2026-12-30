package com.luisbaquiax.votingservice.modules.voting;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(OutputCaptureExtension.class)
class VotacionIT extends EntornoVotacion {

    private static final String PAPELETA = ELECCION + "/papeleta";
    private static final String PARTICIPACION = ELECCION + "/participacion";

    @Autowired
    private LoggingSystem logs;

    @Test
    void elCiudadanoVeSuPapeletaYVotaUnaSolaVez() throws Exception {
        consultar(PAPELETA, ciudadano(ANA)).andExpect(status().isOk())
                .andExpect(jsonPath("$.municipio").value("0101"))
                .andExpect(jsonPath("$.yaVoto").value(false))
                .andExpect(jsonPath("$.presidencia.length()").value(2))
                .andExpect(jsonPath("$.alcaldia.length()").value(1))
                .andExpect(jsonPath("$.alcaldia[0].siglas").value("AAA"));

        votar(ANA, voto(candidaturaDe("BBB", null), candidaturaDe("AAA", "0101")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$.eleccion").value("EG-PRUEBA"))
                .andExpect(jsonPath("$.aceptadoEn").isNotEmpty());

        error(votar(ANA, EN_BLANCO), 409, "ya-voto");
        error(votar(ANA, "{}"), 409, "ya-voto");
        consultar(PAPELETA, ciudadano(ANA)).andExpect(jsonPath("$.yaVoto").value(true));
        assertThat(contar("voting.participation where citizen_cui = '" + ANA + "'")).isEqualTo(1);
        assertThat(contar("voting.ballot where municipality_code = '0101'")).isEqualTo(1);
        assertThat(contar("voting.ballot_selection where not is_blank")).isEqualTo(2);
        assertThat(contar("voting.outbox_event")).isZero();
    }

    @Test
    void cadaRechazoDaSuMotivoYNoRegistraNada() throws Exception {
        long presidencia = candidaturaDe("AAA", null);

        error(votar(ANA, "{}"), 400, "papeleta-incompleta");
        error(votar(ANA, "{\"selecciones\":[null]}"), 400, "papeleta-incompleta");
        error(votar(ANA, EN_BLANCO.replace("true", "false")), 400, "seleccion-invalida");
        error(votar(ANA, "{\"selecciones\":[{\"cargo\":\"OTRO\"}]}"), 400, "solicitud-invalida");
        error(votar(ANA, voto(presidencia, candidaturaDe("AAA", "0901"))),
                422, "candidatura-fuera-de-papeleta");
        error(votar("1000000000303", EN_BLANCO), 403, "no-empadronado");
        error(consultar(PAPELETA, ciudadano("1000000000303")), 403, "no-empadronado");

        jdbc.update("update voting.election_ref set voting_end = now() - interval '1 second'");
        error(votar(ANA, EN_BLANCO), 409, "jornada-finalizada");
        jdbc.update("update voting.election_ref set status = 'CERRADA'");
        error(votar(ANA, EN_BLANCO), 409, "eleccion-estado-no-permitido");

        assertThat(contar("voting.participation")).isZero();
        assertThat(contar("voting.ballot")).isZero();
    }

    @Test
    void aplicaLosPermisos() throws Exception {
        mockMvc.perform(get(PAPELETA)).andExpect(status().isUnauthorized());
        mockMvc.perform(post(VOTOS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EN_BLANCO))
                .andExpect(status().isUnauthorized());

        error(consultar(PAPELETA, administrador()), 403, "acceso-denegado");
        error(mockMvc.perform(post(VOTOS)
                .contentType(MediaType.APPLICATION_JSON)
                .content(EN_BLANCO)
                .with(administrador())), 403, "acceso-denegado");
        error(mockMvc.perform(post("/api/v1/elecciones/OTRA/votos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(EN_BLANCO)
                .with(ciudadano(ANA))), 404, "eleccion-no-encontrada");
    }

    @Test
    void unVotoAceptadoNoSeEditaNiSeElimina() throws Exception {
        votar(ANA, EN_BLANCO).andExpect(status().isCreated());

        for (String tabla : new String[] {"participation", "ballot", "ballot_selection"})
            assertThatThrownBy(() -> jdbc.update("delete from voting." + tabla))
                    .hasMessageContaining("inmutables");
        assertThatThrownBy(() -> jdbc.update("update voting.ballot set municipality_code = '0901'"))
                .hasMessageContaining("inmutables");
    }

    @Test
    void siNoSeGuardaLaPapeletaTampocoLaParticipacion() throws Exception {
        jdbc.execute("alter table voting.ballot_selection add constraint falla check (false)");
        try {
            error(votar(ANA, EN_BLANCO), 500, "error-interno");
        } finally {
            jdbc.execute("alter table voting.ballot_selection drop constraint falla");
        }

        assertThat(contar("voting.participation")).isZero();
        assertThat(contar("voting.ballot")).isZero();
    }

    @Test
    void losLogsNoMuestranElCuiNiLasSelecciones(CapturedOutput salida) throws Exception {
        logs.setLogLevel("org.springframework.web", LogLevel.DEBUG);
        try {
            votar(ANA, voto(candidaturaDe("AAA", null), candidaturaDe("AAA", "0101")))
                    .andExpect(status().isCreated());
            error(votar(ANA, EN_BLANCO), 409, "ya-voto");
            error(votar(LUIS, voto(candidaturaDe("AAA", null), candidaturaDe("AAA", "0901"))),
                    422, "candidatura-fuera-de-papeleta");
        } finally {
            logs.setLogLevel("org.springframework.web", null);
        }

        assertThat(salida.getAll())
                .contains("EmitirVotoRequest[oculto]")
                .doesNotContain(ANA, LUIS, "candidaturaId", "votoEnBlanco", "PRESIDENCIA");
    }

    @Test
    void laParticipacionEsPublicaDesdeLaApertura() throws Exception {
        votar(ANA, EN_BLANCO).andExpect(status().isCreated());

        mockMvc.perform(get(PARTICIPACION)).andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.contenido[0].empadronados").value(3))
                .andExpect(jsonPath("$.contenido[0].papeletas").value(1))
                .andExpect(jsonPath("$.contenido[0].porcentajeParticipacion").value(33.33))
                .andExpect(jsonPath("$.contenido[0].abstencion").value(2))
                .andExpect(jsonPath("$.contenido[0].porcentajeAbstencion").value(66.67));
        mockMvc.perform(get(PARTICIPACION + "?nivel=MUNICIPAL"))
                .andExpect(jsonPath("$.total").value(2));
        mockMvc.perform(get(PARTICIPACION + "?departamento=09"))
                .andExpect(jsonPath("$.contenido[0].nivel").value("DEPARTAMENTAL"))
                .andExpect(jsonPath("$.contenido[0].papeletas").value(0));
        mockMvc.perform(get(PARTICIPACION + "?municipio=0101"))
                .andExpect(jsonPath("$.contenido[0].nivel").value("MUNICIPAL"))
                .andExpect(jsonPath("$.contenido[0].porcentajeParticipacion").value(50.0));
        error(mockMvc.perform(get(PARTICIPACION + "?nivel=MESA")), 400, "validacion");

        jdbc.update("update voting.election_ref set status = 'PROGRAMADA'");
        error(mockMvc.perform(get(PARTICIPACION)), 409, "participacion-no-disponible");
    }
}
