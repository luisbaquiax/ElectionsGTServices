package com.luisbaquiax.adminelectoralservice.modules.adminelectoral;

import com.jayway.jsonpath.JsonPath;
import com.luisbaquiax.adminelectoralservice.TokensPrueba;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.ResultActions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** La capacidad nunca se excede y repetir una operación no cambia el resultado. */
class ReservasIT extends EntornoSolicitudes {

    private final UUID saga = UUID.randomUUID();

    @BeforeEach
    void programarEleccion() {
        jdbc.update("""
                update adminelectoral.election
                set status = 'PROGRAMADA',
                    party_registration_deadline = now() - interval '2 days',
                    candidacy_registration_deadline = now() - interval '1 day'
                """);
    }

    @Test
    void reservarDosVecesDevuelveLaMismaMesa() throws Exception {
        mesa("M-1", 1);
        mesa("M-2", 3);

        for (int i = 0; i < 2; i++)
            reservar(saga, "0101")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.mesa").value("M-2"))
                    .andExpect(jsonPath("$.centro").value("C-1"))
                    .andExpect(jsonPath("$.nombreCentro").value("Centro"))
                    .andExpect(jsonPath("$.direccion").value("Parque"));

        assertThat(ocupados()).isEqualTo(1);
    }

    @Test
    void liberarDosVecesLiberaUnSoloLugar() throws Exception {
        mesa("M-1", 3);
        reservar(UUID.randomUUID(), "0101").andExpect(status().isOk());
        reservar(saga, "0101").andExpect(status().isOk());

        liberar(saga).andExpect(status().isNoContent());
        liberar(saga).andExpect(status().isNoContent());

        assertThat(ocupados()).isEqualTo(1);
        error(reservar(saga, "0101"), 409, "reserva-liberada");
    }

    @Test
    void siLaLiberacionLlegaAntesLaReservaTardiaNoOcupaLugar() throws Exception {
        mesa("M-1", 1);

        liberar(saga).andExpect(status().isNoContent());

        error(reservar(saga, "0101"), 409, "reserva-liberada");
        assertThat(ocupados()).isZero();
    }

    @Test
    void rechazaLoQueNoProcede() throws Exception {
        mesa("M-1", 1);
        error(reservar(saga, "0901"), 422, "municipio-sin-centros");
        error(reservar(saga, "x"), 400, "validacion");
        reservar(saga, "0101").andExpect(status().isOk());
        error(reservar(UUID.randomUUID(), "0101"), 409, "sin-cupo");

        jdbc.update("update adminelectoral.election set status = 'ABIERTA'");
        error(reservar(UUID.randomUUID(), "0101"), 409, "eleccion-estado-no-permitido");
        // Repetir una reserva existente y compensarla sigue siendo posible.
        reservar(saga, "0101").andExpect(status().isOk());
        liberar(saga).andExpect(status().isNoContent());
        assertThat(ocupados()).isZero();
    }

    @Test
    void soloLaUsaPadronService() throws Exception {
        String ruta = "/internal/reservas/" + saga;
        mockMvc.perform(delete(ruta)).andExpect(status().isUnauthorized());
        mockMvc.perform(delete(ruta)
                        .header("Authorization", "Bearer " + TokensPrueba.administrador()))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete(ruta)
                        .header("Authorization", "Bearer " + TokensPrueba.servicio("otro-service")))
                .andExpect(status().isUnauthorized());
    }

    @RepeatedTest(10)
    void nuncaExcedeLaCapacidadDeLasMesas() throws Exception {
        mesa("M-1", 2);
        mesa("M-2", 3);

        List<String> errores = reservarALaVez(
                Stream.generate(UUID::randomUUID).limit(20).toList());

        assertThat(errores).hasSize(15).containsOnly("sin-cupo");
        assertThat(ocupados()).isEqualTo(5);
        assertThat(mesasQueNoCuadran()).isZero();
    }

    @RepeatedTest(10)
    void laMismaSagaALaVezOcupaUnSoloLugar() throws Exception {
        mesa("M-1", 1);

        assertThat(reservarALaVez(Collections.nCopies(6, saga))).isEmpty();

        assertThat(ocupados()).isEqualTo(1);
        assertThat(mesasQueNoCuadran()).isZero();
    }

    private void mesa(String codigo, int capacidad) {
        jdbc.update("""
                insert into adminelectoral.polling_table (center_id, code, capacity)
                select id, ?, ? from adminelectoral.polling_center
                """, codigo, capacidad);
    }

    private ResultActions reservar(UUID sagaId, String municipio) throws Exception {
        long eleccion = jdbc.queryForObject("select id from adminelectoral.election", Long.class);
        return mockMvc.perform(put("/internal/reservas/" + sagaId)
                .header("Authorization", "Bearer " + TokensPrueba.servicio("padron-service"))
                .contentType(APPLICATION_JSON)
                .content("{\"eleccionId\":%d,\"municipio\":\"%s\"}".formatted(eleccion, municipio)));
    }

    private ResultActions liberar(UUID sagaId) throws Exception {
        return mockMvc.perform(delete("/internal/reservas/" + sagaId)
                .header("Authorization", "Bearer " + TokensPrueba.servicio("padron-service")));
    }

    private long ocupados() {
        return jdbc.queryForObject(
                "select sum(occupied) from adminelectoral.polling_table", Long.class);
    }

    private long mesasQueNoCuadran() {
        return contar("""
                adminelectoral.polling_table t
                where t.occupied <> (
                    select count(*) from adminelectoral.table_reservation r
                    where r.table_id = t.id and r.status = 'RESERVADA')
                """);
    }

    /** Devuelve los códigos de error de las solicitudes que no se aceptaron. */
    private List<String> reservarALaVez(List<UUID> sagas) throws Exception {
        CyclicBarrier salida = new CyclicBarrier(sagas.size());
        List<String> errores = new ArrayList<>();
        try (ExecutorService hilos = Executors.newFixedThreadPool(sagas.size())) {
            List<Future<MockHttpServletResponse>> respuestas = new ArrayList<>();
            for (UUID una : sagas)
                respuestas.add(hilos.submit(() -> {
                    salida.await();
                    return reservar(una, "0101").andReturn().getResponse();
                }));
            for (Future<MockHttpServletResponse> futura : respuestas) {
                MockHttpServletResponse respuesta = futura.get();
                if (respuesta.getStatus() != 200)
                    errores.add(JsonPath.read(respuesta.getContentAsString(), "$.codigo"));
            }
        }
        return errores;
    }
}
