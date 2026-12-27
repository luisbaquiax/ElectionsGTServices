package com.luisbaquiax.padronservice.modules.padron.domain.models;

import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.SagaTransitionNotAllowedException;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.AHORA;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.FALLO;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.POLITICA;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.compensando;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.iniciada;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.reservando;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EjecucionSagaTest {

    private static final Instant LUEGO = AHORA.plusSeconds(10);

    @Test
    void caminoExitosoGuardaTodosLosPasos() {
        EjecucionSaga completada = reservando().completar(8L, LUEGO);

        assertThat(completada.estado()).isEqualTo(EstadoSaga.COMPLETADA);
        assertThat(completada.mesaId()).isEqualTo(8L);
        assertThat(completada.finalizadaEn()).isEqualTo(LUEGO);
        assertThat(completada.proximoIntentoEn()).isNull();
        assertThat(completada.pasos()).extracting(PasoEjecutado::paso).containsExactly(
                PasoSaga.VALIDAR_SOLICITUD,
                PasoSaga.VALIDAR_RENAP,
                PasoSaga.RESERVAR_LUGAR,
                PasoSaga.REGISTRAR_PADRON,
                PasoSaga.CONFIRMAR);
        assertThat(completada.pasos()).extracting(PasoEjecutado::resultado)
                .containsOnly(ResultadoPaso.EXITOSO);
    }

    @Test
    void enCursoNoSeRetomaAntesDelMargen() {
        assertThat(iniciada().proximoIntentoEn()).isEqualTo(AHORA.plusSeconds(30));
        assertThat(iniciada().prepararReserva(POLITICA, LUEGO).proximoIntentoEn())
                .isEqualTo(LUEGO.plusSeconds(30));
    }

    @Test
    void fallarSinReservaNoSeCompensa() {
        EjecucionSaga fallida = iniciada().fallar(FALLO, LUEGO);

        assertThat(fallida.estado()).isEqualTo(EstadoSaga.FALLIDA);
        assertThat(fallida.fallo()).isEqualTo(FALLO);
        assertThat(fallida.finalizadaEn()).isEqualTo(LUEGO);
        assertThat(fallida.pasos().getLast()).isEqualTo(new PasoEjecutado(
                null, PasoSaga.VALIDAR_RENAP, ResultadoPaso.FALLIDO, "sin-cupo", LUEGO));
    }

    @Test
    void laReservaInciertaSeCompensa() {
        EjecucionSaga compensada = compensando().confirmarLiberacion(LUEGO);

        assertThat(compensando().finalizadaEn()).isNull();
        assertThat(compensada.estado()).isEqualTo(EstadoSaga.COMPENSADA);
        assertThat(compensada.fallo()).isEqualTo(FALLO);
        assertThat(compensada.finalizadaEn()).isEqualTo(LUEGO);
        assertThat(compensada.pasos()).extracting(PasoEjecutado::resultado).endsWith(
                ResultadoPaso.INCIERTO,
                ResultadoPaso.EXITOSO);
    }

    @Test
    void siFallaElPadronConservaLaMesaQueSeDebeLiberar() {
        EjecucionSaga saga = reservando().compensarRegistroFallido(8L, FALLO, POLITICA, LUEGO);

        assertThat(saga.estado()).isEqualTo(EstadoSaga.COMPENSANDO);
        assertThat(saga.mesaId()).isEqualTo(8L);
        assertThat(saga.pasos().getLast().paso()).isEqualTo(PasoSaga.REGISTRAR_PADRON);
        assertThat(saga.confirmarLiberacion(LUEGO).mesaId()).isEqualTo(8L);
    }

    @Test
    void aplazarLaLiberacionSigueCompensandoYEsperaCadaVezMas() {
        Fallo liberacion = new Fallo("liberacion-fallida", "Sin respuesta.");
        EjecucionSaga primera = compensando().aplazarLiberacion(liberacion, POLITICA, LUEGO);
        EjecucionSaga segunda = primera.aplazarLiberacion(liberacion, POLITICA, LUEGO);

        assertThat(segunda.estado()).isEqualTo(EstadoSaga.COMPENSANDO);
        assertThat(segunda.intentos()).isEqualTo(2);
        assertThat(segunda.fallo()).isEqualTo(FALLO);
        assertThat(primera.proximoIntentoEn()).isEqualTo(LUEGO.plusSeconds(5));
        assertThat(segunda.proximoIntentoEn()).isEqualTo(LUEGO.plusSeconds(10));
    }

    @Test
    void alRetomarDecideSegunHastaDondeLlego() {
        assertThat(iniciada().retomar(POLITICA, LUEGO).estado()).isEqualTo(EstadoSaga.FALLIDA);
        assertThat(reservando().retomar(POLITICA, LUEGO).estado())
                .isEqualTo(EstadoSaga.COMPENSANDO);

        EjecucionSaga pendiente = compensando().retomar(POLITICA, LUEGO);
        assertThat(pendiente.fallo()).isEqualTo(FALLO);
        assertThat(pendiente.pasos()).isEqualTo(compensando().pasos());
        assertThat(pendiente.proximoIntentoEn()).isEqualTo(LUEGO.plusSeconds(30));
    }

    @Test
    void rechazaLasTransicionesInvalidas() {
        EjecucionSaga completada = reservando().completar(8L, LUEGO);
        EjecucionSaga compensada = compensando().confirmarLiberacion(LUEGO);

        invalida(() -> iniciada().completar(8L, LUEGO));
        invalida(() -> iniciada().compensarReservaIncierta(FALLO, POLITICA, LUEGO));
        invalida(() -> reservando().prepararReserva(POLITICA, LUEGO));
        invalida(() -> reservando().confirmarLiberacion(LUEGO));
        invalida(() -> compensando().completar(8L, LUEGO));
        invalida(() -> compensando().fallar(FALLO, LUEGO));
        invalida(() -> completada.compensarRegistroFallido(8L, FALLO, POLITICA, LUEGO));
        invalida(() -> completada.fallar(FALLO, LUEGO));
        invalida(() -> compensada.completar(8L, LUEGO));
        invalida(() -> compensada.aplazarLiberacion(FALLO, POLITICA, LUEGO));
    }

    private static void invalida(ThrowingCallable transicion) {
        assertThatThrownBy(transicion).isInstanceOf(SagaTransitionNotAllowedException.class);
    }
}
