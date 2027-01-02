package com.luisbaquiax.votingservice.modules.voting;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.openpdf.text.pdf.PdfReader;
import org.openpdf.text.pdf.parser.PdfTextExtractor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ResultadosIT extends EntornoVotacion {

    private static final String RESULTADOS = ELECCION + "/resultados";
    private static final String VERIFICACION = RESULTADOS + "/verificacion";

    @Test
    void delCierreALosDefinitivos() throws Exception {
        error(consultar(VERIFICACION, administrador()), 409, "escrutinio-no-disponible");
        error(publicar("PRELIMINAR"), 409, "escrutinio-no-disponible");
        votarYCerrar();

        error(resultados("", null), 404, "resultados-no-publicados");
        consultar(VERIFICACION, administrador()).andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("SIN_PUBLICAR"))
                .andExpect(jsonPath("$.participaciones").value(3))
                .andExpect(jsonPath("$.papeletas").value(3))
                .andExpect(jsonPath("$.coincide").value(true))
                .andExpect(jsonPath("$.ambitos.total").value(7));
        error(publicar("DEFINITIVO"), 409, "publicacion-no-permitida");

        publicar("PRELIMINAR").andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PRELIMINAR"));
        error(publicar("PRELIMINAR"), 409, "publicacion-no-permitida");
        resultados("", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PRELIMINAR"))
                .andExpect(jsonPath("$.definitivosEn").isEmpty());
        assertThat(contar("voting.outbox_event")).isZero();

        publicar("DEFINITIVO").andExpect(status().isCreated());
        resultados("", null).andExpect(jsonPath("$.estado").value("DEFINITIVO"));
        assertThat(contar("voting.outbox_event")).isEqualTo(1);
        error(publicar("DEFINITIVO"), 409, "publicacion-no-permitida");
        mockMvc.perform(get(ELECCION + "/participacion")).andExpect(status().isOk());
    }

    @Test
    void presentaVotosBlancosTotalesYPorcentajesPorAmbito() throws Exception {
        votarYCerrar();
        publicar("PRELIMINAR");

        resultados("?nivel=NACIONAL", null)
                .andExpect(jsonPath("$.ambitos.total").value(1))
                .andExpect(jsonPath("$.ambitos.contenido[0].papeletas").value(3))
                .andExpect(jsonPath("$.ambitos.contenido[0].candidaturas[0].siglas").value("AAA"))
                .andExpect(jsonPath("$.ambitos.contenido[0].candidaturas[0].votos").value(2))
                .andExpect(jsonPath("$.ambitos.contenido[0].candidaturas[0].porcentaje")
                        .value(66.67))
                .andExpect(jsonPath("$.ambitos.contenido[0].candidaturas[1].votos").value(0))
                .andExpect(jsonPath("$.ambitos.contenido[0].votosEnBlanco").value(1))
                .andExpect(jsonPath("$.ambitos.contenido[0].porcentajeEnBlanco").value(33.33));
        resultados("?cargo=ALCALDIA", null)
                .andExpect(jsonPath("$.ambitos.total").value(2))
                .andExpect(jsonPath("$.ambitos.contenido[0].municipio").value("0101"))
                .andExpect(jsonPath("$.ambitos.contenido[0].papeletas").value(2));
        resultados("?cargo=PRESIDENCIA&departamento=09", null)
                .andExpect(jsonPath("$.ambitos.total").value(2));
        resultados("?municipio=0901&tamano=1", null)
                .andExpect(jsonPath("$.ambitos.total").value(2))
                .andExpect(jsonPath("$.ambitos.contenido.length()").value(1));
        error(resultados("?cargo=DIPUTADO", null), 400, "validacion");
        error(mockMvc.perform(get("/api/v1/elecciones/OTRA/resultados")),
                404, "eleccion-no-encontrada");
    }

    @Test
    void elFormatoDependeDeAccept() throws Exception {
        votarYCerrar();
        error(resultados("", "application/pdf"), 404, "resultados-no-publicados");
        publicar("PRELIMINAR");
        error(resultados("", "application/pdf"), 409, "pdf-no-disponible");
        publicar("DEFINITIVO");
        for (String accept : new String[] {
                null, "*/*", "application/json", "application/json, application/pdf",
                "application/pdf;q=0.5, application/json"})
            resultados("", accept).andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON));
        resultados("", "text/csv").andExpect(status().isNotAcceptable());

        assertThat(textoDelPdf()).contains(
                "Resultados definitivos", "Alcaldía", "Mixco", "Quetzaltenango", "66.67 %", "100.00 %");
    }

    @Test
    void siFallaElEscrutinioNoGuardaNadaYSePuedeRepetir() throws Exception {
        votar(ANA, EN_BLANCO).andExpect(status().isCreated());
        terminarJornada();
        jdbc.execute("alter table voting.result_tally add constraint falla check (false)");
        try {
            assertThatThrownBy(this::cerrar).isInstanceOf(DataIntegrityViolationException.class);
        } finally {
            jdbc.execute("alter table voting.result_tally drop constraint falla");
        }

        assertThat(estadoDeLaEleccion()).isEqualTo("ABIERTA");
        assertThat(contar("voting.result_publication")).isZero();
        cerrar();
        assertThat(estadoDeLaEleccion()).isEqualTo("CERRADA");
        assertThat(contar("voting.result_publication")).isEqualTo(1);
    }

    @RepeatedTest(5)
    void dosPublicacionesSimultaneasDejanUna() throws Exception {
        votarYCerrar();
        publicar("PRELIMINAR");
        CyclicBarrier salida = new CyclicBarrier(2);
        List<Integer> estados = new ArrayList<>();

        try (ExecutorService hilos = Executors.newFixedThreadPool(2)) {
            List<Future<Integer>> respuestas = new ArrayList<>();
            for (int i = 0; i < 2; i++)
                respuestas.add(hilos.submit(() -> {
                    salida.await();
                    return publicar("DEFINITIVO").andReturn().getResponse().getStatus();
                }));
            for (Future<Integer> respuesta : respuestas)
                estados.add(respuesta.get());
        }

        assertThat(estados).containsExactlyInAnyOrder(201, 409);
    }

    @Test
    void soloElAdministradorVerificaYPublica() throws Exception {
        mockMvc.perform(get(VERIFICACION)).andExpect(status().isUnauthorized());
        error(consultar(VERIFICACION, ciudadano(ANA)), 403, "acceso-denegado");
        String cuerpo = "{\"estado\":\"PRELIMINAR\"}";
        mockMvc.perform(post(RESULTADOS + "/publicaciones")
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isUnauthorized());
        error(mockMvc.perform(post(RESULTADOS + "/publicaciones")
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo)
                .with(ciudadano(ANA))), 403, "acceso-denegado");
        error(publicar("SIN_PUBLICAR"), 400, "validacion");
    }

    /** ANA y EVA votan por AAA; LUIS, en blanco. */
    private void votarYCerrar() throws Exception {
        long presidencia = candidaturaDe("AAA", null);
        votar(ANA, voto(presidencia, candidaturaDe("AAA", "0101")))
                .andExpect(status().isCreated());
        votar(EVA, voto(presidencia, candidaturaDe("AAA", "0901")))
                .andExpect(status().isCreated());
        votar(LUIS, EN_BLANCO).andExpect(status().isCreated());
        terminarJornada();
        cerrar();
    }

    private ResultActions resultados(String filtros, String accept) throws Exception {
        return accept == null
                ? mockMvc.perform(get(RESULTADOS + filtros))
                : mockMvc.perform(get(RESULTADOS + filtros).header(HttpHeaders.ACCEPT, accept));
    }

    private String textoDelPdf() throws Exception {
        byte[] pdf = resultados("", "application/pdf")
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"resultados-EG-PRUEBA.pdf\""))
                .andReturn().getResponse().getContentAsByteArray();
        StringBuilder texto = new StringBuilder();
        try (PdfReader lector = new PdfReader(pdf)) {
            PdfTextExtractor extractor = new PdfTextExtractor(lector);
            for (int pagina = 1; pagina <= lector.getNumberOfPages(); pagina++)
                texto.append(extractor.getTextFromPage(pagina));
        }
        return texto.toString();
    }
}
