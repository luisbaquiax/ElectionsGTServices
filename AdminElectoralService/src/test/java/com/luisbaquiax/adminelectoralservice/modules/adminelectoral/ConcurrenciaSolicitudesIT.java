package com.luisbaquiax.adminelectoralservice.modules.adminelectoral;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Las comprobaciones previas pueden pasar a la vez; decide la base de datos. */
class ConcurrenciaSolicitudesIT extends EntornoSolicitudes {

    @RepeatedTest(5)
    void dosPartidosConElMismoNombreDejanUno() throws Exception {
        List<String> errores = aLaVez(
                () -> inscribirPartido(ANA, "Alianza", "ALI"),
                () -> inscribirPartido(LUIS, " ALIANZA ", "OTR"));

        assertThat(errores).containsExactly("partido-nombre-repetido");
        assertThat(contar("adminelectoral.party")).isEqualTo(1);
        assertThat(contar("adminelectoral.review_history")).isEqualTo(1);
        assertThat(contar("files.stored_file")).isEqualTo(2);
    }

    @RepeatedTest(5)
    void dosRevisoresDejanUnaSolaResolucion() throws Exception {
        inscribirPartido(ANA, "Alianza", "ALI").andExpect(status().isCreated());
        String ruta = ultima("party", "partidos");

        List<String> errores = aLaVez(
                () -> revisar(ruta, "APROBADO", "", 0),
                () -> revisar(ruta, "RECHAZADO", "Documento falso", 0));

        assertThat(errores).hasSize(1).first()
                .isIn("modificacion-concurrente", "revision-no-permitida");
        assertThat(contar("adminelectoral.review_history")).isEqualTo(2);
        assertThat(contar("""
                adminelectoral.party p
                join adminelectoral.review_history h
                  on h.party_id = p.id and h.new_status = p.status
                """)).isEqualTo(1);
    }

    @RepeatedTest(5)
    void elMismoCandidatoEnDosCargosDejaUno() throws Exception {
        partidoAprobado(ANA, "Alianza", "ALI");

        List<String> errores = aLaVez(
                () -> inscribirCandidatura(ANA, CANDIDATO, "PRESIDENCIA", ""),
                () -> inscribirCandidatura(ANA, CANDIDATO, "ALCALDIA", "0101"));

        assertThat(errores).containsExactly("candidato-repetido");
        assertThat(contar("adminelectoral.candidacy")).isEqualTo(1);
    }

    /** Devuelve los códigos de error de las peticiones que no se aceptaron. */
    private static List<String> aLaVez(
            Callable<ResultActions> una,
            Callable<ResultActions> otra) throws Exception {

        CyclicBarrier salida = new CyclicBarrier(2);
        List<String> errores = new ArrayList<>();
        try (ExecutorService hilos = Executors.newFixedThreadPool(2)) {
            List<Future<MvcResult>> resultados = new ArrayList<>();
            for (Callable<ResultActions> peticion : List.of(una, otra))
                resultados.add(hilos.submit(() -> {
                    salida.await();
                    return peticion.call().andReturn();
                }));
            for (Future<MvcResult> resultado : resultados) {
                MockHttpServletResponse respuesta = resultado.get().getResponse();
                if (respuesta.getStatus() >= 400)
                    errores.add(JsonPath.read(respuesta.getContentAsString(), "$.codigo"));
            }
        }
        return errores;
    }
}
