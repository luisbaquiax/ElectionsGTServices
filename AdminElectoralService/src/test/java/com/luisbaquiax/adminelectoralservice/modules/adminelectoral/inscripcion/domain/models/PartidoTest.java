package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;

class PartidoTest {

    private static final Instant AHORA = Instant.parse("2026-06-01T12:00:00Z");
    private static final Cui REPRESENTANTE = new Cui("2000000000101");
    private final Partido partido = Partido.inscribir(
            1, " Partido ", "PA", "55555555", REPRESENTANTE, 10, 20, AHORA);

    @Test
    void comienzaPendiente() {
        assertThat(partido.id()).isNull();
        assertThat(partido.estado()).isEqualTo(EstadoSolicitud.PENDIENTE);
        assertThat(partido.nombre()).isEqualTo("Partido");
    }

    @Test
    void observarYRechazarExigenMotivo() {
        fallaCon("motivo-obligatorio",
                () -> partido.revisar(EstadoSolicitud.OBSERVADO, null, 0, AHORA));
        fallaCon("motivo-obligatorio",
                () -> partido.revisar(EstadoSolicitud.RECHAZADO, " ", 0, AHORA));
        assertThat(partido.revisar(EstadoSolicitud.APROBADO, null, 0, AHORA).estado())
                .isEqualTo(EstadoSolicitud.APROBADO);
    }

    @Test
    void noSeRevisaUnaVersionAnterior() {
        fallaCon("modificacion-concurrente",
                () -> partido.revisar(EstadoSolicitud.APROBADO, null, 1, AHORA));
    }

    @Test
    void noSeRevisaDosVeces() {
        Partido aprobado = partido.revisar(EstadoSolicitud.APROBADO, null, 0, AHORA);

        fallaCon("revision-no-permitida",
                () -> aprobado.revisar(EstadoSolicitud.RECHAZADO, "Ilegible", 0, AHORA));
    }

    @Test
    void elRepresentanteNoPuedeSerCandidato() {
        partido.exigirCandidatoDistinto(new Cui("2000000010101"));
        fallaCon("candidato-es-representante",
                () -> partido.exigirCandidatoDistinto(REPRESENTANTE));
    }
}
