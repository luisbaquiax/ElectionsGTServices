package com.luisbaquiax.adminelectoralservice.modules.adminelectoral;

import com.luisbaquiax.adminelectoralservice.TokensPrueba;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events.RevisionResuelta;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PartidosIT extends EntornoSolicitudes {

    @LocalServerPort
    private int puerto;

    @Test
    void recorreObservacionCorreccionYAprobacion() throws Exception {
        inscribirPartido(ANA, " Alianza ", "ALI")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Alianza"))
                .andExpect(jsonPath("$.eleccion").value(DatosElectorales.CODIGO))
                .andExpect(jsonPath("$.representante").value(ANA))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));
        String ruta = ultima("party", "partidos");
        consultar(ELECCION + "/partidos", anonymous()).andExpect(jsonPath("$.total").value(0));

        error(revisar(ruta, "OBSERVADO", " ", 0), 400, "motivo-obligatorio");
        revisar(ruta, "OBSERVADO", "Logotipo ilegible", 0).andExpect(status().isOk());
        corregir(ruta, ANA, "ALZ", 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.siglas").value("ALZ"));
        error(revisar(ruta, "APROBADO", "", 0), 409, "modificacion-concurrente");
        revisar(ruta, "APROBADO", "", 2).andExpect(status().isOk());

        consultar(ruta, ciudadano(ANA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADO"))
                .andExpect(jsonPath("$.historial.length()").value(4))
                .andExpect(jsonPath("$.historial[0].anterior").doesNotExist())
                .andExpect(jsonPath("$.historial[1].motivo").value("Logotipo ilegible"))
                .andExpect(jsonPath("$.historial[1].usuarioId").value(2))
                .andExpect(jsonPath("$.historial[2].nuevo").value("PENDIENTE"))
                .andExpect(jsonPath("$.historial[3].nuevo").value("APROBADO"));
        // Un evento por cada envío y resolución aceptados; las solicitudes rechazadas, ninguno.
        assertThat(jdbc.queryForList(
                "select event_type from shared.outbox_event order by created_at", String.class))
                .containsExactly(
                        "PartidoEnviado",
                        "RevisionResuelta",
                        "PartidoEnviado",
                        "RevisionResuelta");
        // Solo el logotipo queda público; la corrección no dejó archivos sobrantes.
        assertThat(contar("files.stored_file")).isEqualTo(2);
        assertThat(jdbc.queryForList(
                "select content_type from files.stored_file where visibility = 'PUBLIC'",
                String.class)).containsExactly("image/png");
    }

    @Test
    void unAnonimoSoloVeAprobadosYSinDatosPrivados() throws Exception {
        partidoAprobado(ANA, "Alianza", "ALI");
        inscribirPartido(LUIS, "Pendiente", "PEN").andExpect(status().isCreated());

        consultar(ELECCION + "/partidos", anonymous())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.contenido[0].length()").value(4))
                .andExpect(jsonPath("$.contenido[0].nombre").value("Alianza"))
                .andExpect(content().string(not(containsString(ANA))))
                .andExpect(content().string(not(containsString("55500001"))));
        error(consultar("/api/v1/elecciones/X/partidos", anonymous()),
                404, "eleccion-no-encontrada");
    }

    @Test
    void protegeLasSolicitudesPorRolYPorDueno() throws Exception {
        inscribirPartido(ANA, "Alianza", "ALI").andExpect(status().isCreated());
        String ruta = ultima("party", "partidos");

        for (String privada : List.of(
                ruta, ruta + "/documento", ruta + "/logotipo", "/api/v1/solicitudes/partidos"))
            consultar(privada, anonymous()).andExpect(status().isUnauthorized());
        for (String ajena : List.of(ruta, ruta + "/documento", ruta + "/logotipo"))
            error(consultar(ajena, ciudadano(LUIS)), 403, "solicitud-ajena");
        error(corregir(ruta, LUIS, "ALZ", 0), 403, "solicitud-ajena");
        error(mockMvc.perform(post(ruta + "/revisiones")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"estado\":\"APROBADO\",\"version\":0}")
                .with(ciudadano(ANA))), 403, "acceso-denegado");
        error(inscribirPartido(revisor(), "Otro", "OTR"), 403, "acceso-denegado");
        inscribirPartido(anonymous(), "Otro", "OTR").andExpect(status().isUnauthorized());
        error(consultar("/api/v1/partidos/999999", revisor()), 404, "partido-no-encontrado");

        for (RequestPostProcessor permitido : List.of(
                ciudadano(ANA), revisor(), personal("ADMINISTRADOR_ELECTORAL")))
            consultar(ruta + "/documento", permitido)
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                    .andExpect(content().bytes(PDF));
        consultar(ruta + "/logotipo", revisor())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
    }

    @Test
    void cadaQuienListaLasSolicitudesQueLeCorresponden() throws Exception {
        partidoAprobado(ANA, "Alianza", "ALI");
        inscribirPartido(LUIS, "Bloque", "BLO").andExpect(status().isCreated());
        String lista = "/api/v1/solicitudes/partidos";

        consultar(lista, ciudadano(LUIS))
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.contenido[0].siglas").value("BLO"))
                .andExpect(jsonPath("$.contenido[0].historial.length()").value(1));
        consultar(lista, revisor()).andExpect(jsonPath("$.total").value(2));
        consultar(lista + "?estado=PENDIENTE", revisor())
                .andExpect(jsonPath("$.total").value(1));
        error(consultar(lista + "?estado=OTRO", revisor()), 400, "validacion");
    }

    @Test
    void validaCamposDuplicadosYPlazo() throws Exception {
        error(inscribirPartido(ANA, " ", "DEMASIADO-LARGAS"), 400, "validacion");
        error(mockMvc.perform(multipart(ELECCION + "/partidos")
                .param("nombre", "Alianza")
                .param("siglas", "ALI")
                .param("telefono", "55500001")
                .with(ciudadano(ANA))), 400, "validacion");
        inscribirPartido(ANA, "Alianza", "ALI").andExpect(status().isCreated());

        error(inscribirPartido(ANA, "Otro", "OTR"), 409, "representante-con-partido");
        error(inscribirPartido(LUIS, " ALIANZA ", "OTR"), 409, "partido-nombre-repetido");
        error(inscribirPartido(LUIS, "Otro", "ali"), 409, "partido-siglas-repetidas");

        jdbc.update("""
                update adminelectoral.election
                set party_registration_deadline = now() - interval '1 minute'
                """);
        error(inscribirPartido(LUIS, "Otro", "OTR"), 409, "plazo-vencido");
        assertThat(contar("files.stored_file")).isEqualTo(2);
    }

    @Test
    void unPartidoRechazadoLiberaSuNombreYAlRepresentante() throws Exception {
        inscribirPartido(ANA, "Alianza", "ALI").andExpect(status().isCreated());
        String ruta = ultima("party", "partidos");
        revisar(ruta, "RECHAZADO", "Documentación falsa", 0).andExpect(status().isOk());

        error(revisar(ruta, "APROBADO", "", 1), 409, "revision-no-permitida");
        error(corregir(ruta, ANA, "ALI", 1), 409, "solicitud-no-editable");
        inscribirPartido(ANA, "alianza", "ali").andExpect(status().isCreated());
    }

    /** MockMvc no pasa por Tomcat, que es quien interpreta un PUT multipart. */
    @Test
    void elServidorRealAceptaUnPutMultipart() throws Exception {
        inscribirPartido(ANA, "Alianza", "ALI").andExpect(status().isCreated());
        String ruta = ultima("party", "partidos");
        revisar(ruta, "OBSERVADO", "Corrija las siglas", 0).andExpect(status().isOk());
        String token = TokensPrueba.ciudadano(ANA);
        MultiValueMap<String, Object> cuerpo = new LinkedMultiValueMap<>();
        cuerpo.add("nombre", "Alianza Única");
        cuerpo.add("siglas", "ALU");
        cuerpo.add("telefono", "55500002");
        cuerpo.add("version", "1");
        cuerpo.add("logotipo", new ByteArrayResource(PNG) {
            @Override
            public String getFilename() {
                return "nuevo.png";
            }
        });

        String respuesta = RestClient.create("http://localhost:" + puerto)
                .put()
                .uri(ruta)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(cuerpo)
                .retrieve()
                .body(String.class);

        assertThat(respuesta).contains("Alianza Única", "\"siglas\":\"ALU\"", "PENDIENTE");
        assertThat(contar("files.stored_file where original_name = 'nuevo.png'")).isEqualTo(1);
    }

    private ResultActions corregir(String ruta, String cui, String siglas, long version)
            throws Exception {

        return mockMvc.perform(multipart(HttpMethod.PUT, ruta)
                .file(new MockMultipartFile("logotipo", "nuevo.png", "image/png", PNG))
                .param("nombre", "Alianza")
                .param("siglas", siglas)
                .param("telefono", "55500002")
                .param("version", String.valueOf(version))
                .with(ciudadano(cui)));
    }
}
