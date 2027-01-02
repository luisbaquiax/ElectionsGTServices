package com.luisbaquiax.votingservice.modules.voting.domain.models;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.CIERRE;
import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

class EleccionReferenciaTest {

    private static final Instant INICIO = CIERRE.minusSeconds(39600);
    private static final EleccionReferencia PROGRAMADA =
            EleccionReferencia.programada(1, "E-1", "Elección", INICIO, CIERRE);

    @Test
    void elEstadoNuncaRetrocede() {
        EleccionReferencia cerrada = PROGRAMADA.abrir().cerrar();

        assertThat(cerrada.estaCerrada()).isTrue();
        assertThat(cerrada.abrir()).isEqualTo(cerrada);
        assertThat(cerrada.cerrar()).isEqualTo(cerrada);
        assertThat(PROGRAMADA.abrir().abrir().estado()).isEqualTo(EstadoEleccion.ABIERTA);
    }

    /** Si EleccionAbierta terminó en la cola de fallidos, el cierre se respeta igual. */
    @Test
    void sePuedeCerrarSinHaberVistoLaApertura() {
        assertThat(PROGRAMADA.cerrar().estaCerrada()).isTrue();
    }

    @Test
    void soloSeVotaAbiertaYAntesDelCierre() {
        EleccionReferencia abierta = PROGRAMADA.abrir();

        assertThatNoException().isThrownBy(
                () -> abierta.exigirVotacionEnCurso(CIERRE.minusNanos(1)));
        fallaCon("jornada-finalizada", () -> abierta.exigirVotacionEnCurso(CIERRE));
        fallaCon("eleccion-estado-no-permitido", () -> PROGRAMADA.exigirVotacionEnCurso(INICIO));
        fallaCon("eleccion-estado-no-permitido",
                () -> abierta.cerrar().exigirVotacionEnCurso(INICIO));
    }

    @Test
    void laParticipacionSeConsultaDesdeLaApertura() {
        fallaCon("participacion-no-disponible", PROGRAMADA::exigirParticipacionDisponible);
        assertThatNoException().isThrownBy(() -> {
            PROGRAMADA.abrir().exigirParticipacionDisponible();
            PROGRAMADA.cerrar().exigirParticipacionDisponible();
        });
    }
}
