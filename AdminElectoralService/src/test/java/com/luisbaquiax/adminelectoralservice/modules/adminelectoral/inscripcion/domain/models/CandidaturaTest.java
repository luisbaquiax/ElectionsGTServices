package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;

class CandidaturaTest {

    private static final Instant AHORA = Instant.parse("2026-06-01T12:00:00Z");
    private static final Cui CANDIDATO = new Cui("2000000000101");
    private final Candidatura candidatura = inscribir(Cargo.ALCALDIA, "0101");

    @Test
    void comienzaPendiente() {
        assertThat(candidatura.id()).isNull();
        assertThat(candidatura.estado()).isEqualTo(EstadoSolicitud.PENDIENTE);
    }

    @Test
    void soloLaAlcaldiaLlevaMunicipio() {
        assertThat(inscribir(Cargo.PRESIDENCIA, null).municipio()).isNull();
        fallaCon("municipio-no-corresponde", () -> inscribir(Cargo.ALCALDIA, null));
        fallaCon("municipio-no-corresponde", () -> inscribir(Cargo.PRESIDENCIA, "0101"));
    }

    @Test
    void corregirTampocoPermiteUnMunicipioInvalido() {
        Candidatura observada = candidatura.revisar(
                EstadoSolicitud.OBSERVADO, "Ilegible", 0, AHORA);

        fallaCon("municipio-no-corresponde", () -> observada.corregir(
                CANDIDATO, "Ana", Cargo.PRESIDENCIA, "0101", 30, 40, AHORA));
    }

    @Test
    void observarYRechazarExigenMotivo() {
        fallaCon("motivo-obligatorio",
                () -> candidatura.revisar(EstadoSolicitud.OBSERVADO, null, 0, AHORA));
        fallaCon("motivo-obligatorio",
                () -> candidatura.revisar(EstadoSolicitud.RECHAZADO, " ", 0, AHORA));
        assertThat(candidatura.revisar(EstadoSolicitud.APROBADO, null, 0, AHORA).estado())
                .isEqualTo(EstadoSolicitud.APROBADO);
    }

    @Test
    void noSeRevisaUnaVersionAnterior() {
        fallaCon("modificacion-concurrente",
                () -> candidatura.revisar(EstadoSolicitud.APROBADO, null, 1, AHORA));
    }

    @Test
    void noSeRevisaDosVeces() {
        Candidatura aprobada = candidatura.revisar(EstadoSolicitud.APROBADO, null, 0, AHORA);

        fallaCon("revision-no-permitida",
                () -> aprobada.revisar(EstadoSolicitud.RECHAZADO, "Ilegible", 0, AHORA));
    }

    private static Candidatura inscribir(Cargo cargo, String municipio) {
        return Candidatura.inscribir(1, 5, CANDIDATO, "Ana", cargo, municipio, 30, 40, AHORA);
    }
}
