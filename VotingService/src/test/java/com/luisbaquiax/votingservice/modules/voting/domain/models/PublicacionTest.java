package com.luisbaquiax.votingservice.modules.voting.domain.models;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.fallaCon;
import static org.assertj.core.api.Assertions.assertThatNoException;

class PublicacionTest {

    private static final Instant AHORA = Instant.parse("2026-06-01T12:00:00Z");
    private static final Publicacion ESCRUTADA = Publicacion.escrutada(1, AHORA);
    private static final Publicacion PRELIMINAR =
            ESCRUTADA.publicar(EstadoPublicacion.PRELIMINAR, AHORA);
    private static final Publicacion DEFINITIVA =
            PRELIMINAR.publicar(EstadoPublicacion.DEFINITIVO, AHORA);

    @Test
    void sonVisiblesDesdeLosPreliminares() {
        fallaCon("resultados-no-publicados", ESCRUTADA::exigirPublicada);
        assertThatNoException().isThrownBy(PRELIMINAR::exigirPublicada);
        assertThatNoException().isThrownBy(DEFINITIVA::exigirPublicada);
    }

    @Test
    void soloLosDefinitivosSeExportan() {
        fallaCon("pdf-no-disponible", ESCRUTADA::exigirDefinitiva);
        fallaCon("pdf-no-disponible", PRELIMINAR::exigirDefinitiva);
        assertThatNoException().isThrownBy(DEFINITIVA::exigirDefinitiva);
    }

    @Test
    void noSePuedeSaltarLosPreliminares() {
        fallaCon("publicacion-no-permitida",
                () -> ESCRUTADA.publicar(EstadoPublicacion.DEFINITIVO, AHORA));
    }
}
