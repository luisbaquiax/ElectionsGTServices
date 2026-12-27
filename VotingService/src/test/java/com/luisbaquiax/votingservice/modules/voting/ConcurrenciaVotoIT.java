package com.luisbaquiax.votingservice.modules.voting;

import com.jayway.jsonpath.JsonPath;
import com.luisbaquiax.votingservice.modules.shared.Cui;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Cargo;
import com.luisbaquiax.votingservice.modules.voting.usecases.emitirvoto.application.EmitirVotoCommand.Opcion;
import com.luisbaquiax.votingservice.modules.voting.usecases.emitirvoto.application.EmitirVotoCommand;
import com.luisbaquiax.votingservice.modules.voting.usecases.emitirvoto.application.EmitirVotoUseCase;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Una sola papeleta ante solicitudes simultáneas, como exige el enunciado, y ningún voto
 * aceptado fuera del escrutinio.
 */
class ConcurrenciaVotoIT extends EntornoVotacion {

    private static final int INTENTOS = 8;

    @Autowired
    private EmitirVotoUseCase emitirVoto;

    @RepeatedTest(10)
    void elMismoCiudadanoDejaUnaParticipacionYUnaPapeleta() throws Exception {
        String conCandidatos = voto(candidaturaDe("AAA", null), candidaturaDe("AAA", "0101"));
        CyclicBarrier salida = new CyclicBarrier(INTENTOS);
        List<Integer> estados = new ArrayList<>();
        List<String> errores = new ArrayList<>();

        try (ExecutorService hilos = Executors.newFixedThreadPool(INTENTOS)) {
            List<Future<MockHttpServletResponse>> respuestas = new ArrayList<>();
            for (int i = 0; i < INTENTOS; i++) {
                String cuerpo = i % 2 == 0 ? conCandidatos : EN_BLANCO;
                respuestas.add(hilos.submit(() -> {
                    salida.await();
                    return votar(ANA, cuerpo).andReturn().getResponse();
                }));
            }
            for (Future<MockHttpServletResponse> futura : respuestas) {
                MockHttpServletResponse respuesta = futura.get();
                estados.add(respuesta.getStatus());
                if (respuesta.getStatus() != 201)
                    errores.add(JsonPath.read(respuesta.getContentAsString(), "$.codigo"));
            }
        }

        assertThat(estados).containsOnlyOnce(201);
        assertThat(errores).hasSize(INTENTOS - 1).containsOnly("ya-voto");
        assertThat(contar("voting.participation")).isEqualTo(1);
        assertThat(contar("voting.ballot")).isEqualTo(1);
        assertThat(contar("voting.ballot_selection")).isEqualTo(2);
    }

    @Test
    void elCierreEsperaAlVotoEnCursoYLoCuenta() throws Exception {
        jdbc.update("""
                update voting.election_ref set voting_end = now() + interval '2 seconds'
                """);
        try (ExecutorService hilo = Executors.newSingleThreadExecutor()) {
            Future<?> cierre = transaccion.execute(estado -> {
                emitirVoto.ejecutar(new EmitirVotoCommand(
                        "EG-PRUEBA",
                        new Cui(ANA),
                        List.of(new Opcion(Cargo.PRESIDENCIA, null, true),
                                new Opcion(Cargo.ALCALDIA, null, true))));
                // El voto está aceptado pero sin confirmar; la jornada termina mientras tanto.
                esperarFinDeJornada();
                Future<?> enEspera = hilo.submit(this::cerrar);
                assertThatExceptionOfType(TimeoutException.class)
                        .isThrownBy(() -> enEspera.get(1, TimeUnit.SECONDS));
                return enEspera;
            });
            cierre.get();
        }

        assertThat(contar("voting.ballot")).isEqualTo(1);
        assertThat(jdbc.queryForObject("""
                select sum(votes) from voting.result_tally
                where position = 'PRESIDENCIA' and scope_level = 'NACIONAL'
                """, Long.class)).isEqualTo(1);
        error(votar(LUIS, EN_BLANCO), 409, "eleccion-estado-no-permitido");
    }

    private static void esperarFinDeJornada() {
        try {
            TimeUnit.MILLISECONDS.sleep(2100);
        } catch (InterruptedException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
