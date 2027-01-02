package com.luisbaquiax.adminelectoralservice.modules.adminelectoral;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CandidaturasIT extends EntornoSolicitudes {

    @Test
    void recorreObservacionCorreccionYAprobacion() throws Exception {
        partidoAprobado(ANA, "Alianza", "ALI");
        inscribirCandidatura(ANA, CANDIDATO, "ALCALDIA", "0101")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Ana Lucía Pérez"))
                .andExpect(jsonPath("$.partido.siglas").value("ALI"))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));
        String ruta = ultima("candidacy", "candidaturas");
        revisar(ruta, "OBSERVADO", "Cargo equivocado", 0).andExpect(status().isOk());

        mockMvc.perform(multipart(HttpMethod.PUT, ruta)
                        .param("cui", CANDIDATO)
                        .param("cargo", "PRESIDENCIA")
                        .param("version", "1")
                        .with(ciudadano(ANA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cargo").value("PRESIDENCIA"))
                .andExpect(jsonPath("$.municipio").doesNotExist());
        revisar(ruta, "APROBADO", "", 2)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.historial.length()").value(4));

        consultar(ELECCION + "/candidaturas", anonymous())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.contenido[0].length()").value(6))
                .andExpect(jsonPath("$.contenido[0].nombre").value("Ana Lucía Pérez"))
                .andExpect(content().string(not(containsString(CANDIDATO))));
    }

    @Test
    void filtraPorCargoMunicipioYEstado() throws Exception {
        partidoAprobado(ANA, "Alianza", "ALI");
        inscribirCandidatura(ANA, CANDIDATO, "ALCALDIA", "0101").andExpect(status().isCreated());
        revisar(ultima("candidacy", "candidaturas"), "APROBADO", "", 0)
                .andExpect(status().isOk());
        inscribirCandidatura(ANA, LUIS, "PRESIDENCIA", "").andExpect(status().isCreated());
        String publica = ELECCION + "/candidaturas";
        String privada = "/api/v1/solicitudes/candidaturas";

        total(consultar(publica, anonymous()), 1);
        total(consultar(publica + "?cargo=PRESIDENCIA", anonymous()), 0);
        total(consultar(publica + "?cargo=ALCALDIA&municipio=0101", anonymous()), 1);
        total(consultar(publica + "?municipio=0901", anonymous()), 0);
        total(consultar(privada, ciudadano(ANA)), 2);
        total(consultar(privada, ciudadano(LUIS)), 0);
        total(consultar(privada + "?estado=PENDIENTE&cargo=PRESIDENCIA", revisor()), 1);
        error(consultar(publica + "?cargo=OTRO", anonymous()), 400, "validacion");
    }

    @Test
    void protegeLasSolicitudesPorRolYPorDueno() throws Exception {
        partidoAprobado(ANA, "Alianza", "ALI");
        inscribirCandidatura(ANA, CANDIDATO, "ALCALDIA", "0101").andExpect(status().isCreated());
        String ruta = ultima("candidacy", "candidaturas");

        for (String privada : List.of(ruta, ruta + "/documento", ruta + "/fotografia")) {
            consultar(privada, anonymous()).andExpect(status().isUnauthorized());
            error(consultar(privada, ciudadano(LUIS)), 403, "solicitud-ajena");
            consultar(privada, ciudadano(ANA)).andExpect(status().isOk());
            consultar(privada, revisor()).andExpect(status().isOk());
        }
        error(inscribirCandidatura(revisor(), LUIS, "PRESIDENCIA", ""),
                403, "acceso-denegado");
        inscribirCandidatura(anonymous(), LUIS, "PRESIDENCIA", "")
                .andExpect(status().isUnauthorized());
        error(consultar("/api/v1/candidaturas/999999", revisor()),
                404, "candidatura-no-encontrada");
    }

    @Test
    void aplicaLasReglasDeInscripcion() throws Exception {
        error(inscribirCandidatura(ANA, CANDIDATO, "PRESIDENCIA", ""),
                422, "partido-no-aprobado");
        partidoAprobado(ANA, "Alianza", "ALI");

        error(inscribirCandidatura(ANA, "1", "PRESIDENCIA", ""), 400, "validacion");
        error(inscribirCandidatura(ANA, CANDIDATO, "ALCALDIA", ""),
                400, "municipio-no-corresponde");
        error(inscribirCandidatura(ANA, CANDIDATO, "ALCALDIA", "0901"),
                422, "municipio-sin-centros");
        error(inscribirCandidatura(ANA, ANA, "PRESIDENCIA", ""),
                422, "candidato-es-representante");
        error(inscribirCandidatura(ANA, "2000000000999", "PRESIDENCIA", ""),
                422, "ciudadano-no-encontrado");
        assertThat(contar("files.stored_file")).isEqualTo(2);

        inscribirCandidatura(ANA, CANDIDATO, "PRESIDENCIA", "").andExpect(status().isCreated());
        error(inscribirCandidatura(ANA, CANDIDATO, "ALCALDIA", "0101"),
                409, "candidato-repetido");
        error(inscribirCandidatura(ANA, LUIS, "PRESIDENCIA", ""), 409, "cargo-ya-ocupado");
    }

    private static void total(ResultActions respuesta, int total) throws Exception {
        respuesta.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(total));
    }
}
