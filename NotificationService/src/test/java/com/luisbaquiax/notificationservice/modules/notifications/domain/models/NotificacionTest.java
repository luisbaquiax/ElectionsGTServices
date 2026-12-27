package com.luisbaquiax.notificationservice.modules.notifications.domain.models;

import com.luisbaquiax.notificationservice.modules.notifications.Ejemplos;
import com.luisbaquiax.notificationservice.modules.notifications.domain.exceptions.NotificationNotRetryableException;
import org.junit.jupiter.api.Test;

import static com.luisbaquiax.notificationservice.modules.notifications.Ejemplos.AHORA;
import static com.luisbaquiax.notificationservice.modules.notifications.Ejemplos.CORREO;
import static com.luisbaquiax.notificationservice.modules.notifications.Ejemplos.CUI;
import static com.luisbaquiax.notificationservice.modules.notifications.Ejemplos.POLITICA;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

class NotificacionTest {

    private final Notificacion nueva = Ejemplos.pendiente(Destinatario.porCorreo(CORREO));

    @Test
    void unaNuevaSePuedeEnviarDeInmediato() {
        assertThat(nueva.envio())
                .isEqualTo(new Envio(EstadoEnvio.PENDIENTE, 0, null, AHORA, null, null));
    }

    @Test
    void cadaFalloEsperaMasHastaQuedarFallida() {
        Notificacion primero = nueva.fallida("Sin conexión", POLITICA, AHORA);
        Notificacion segundo = primero.fallida("Sin conexión", POLITICA, AHORA);
        Notificacion tercero = segundo.fallida("Sin conexión", POLITICA, AHORA);

        assertThat(primero.envio()).isEqualTo(new Envio(
                EstadoEnvio.PENDIENTE, 1, AHORA, AHORA.plusSeconds(10), "Sin conexión", null));
        assertThat(segundo.envio().proximoIntentoEn()).isEqualTo(AHORA.plusSeconds(20));
        assertThat(tercero.envio()).isEqualTo(new Envio(
                EstadoEnvio.FALLIDA, 3, AHORA, null, "Sin conexión", null));
    }

    @Test
    void alEnviarseCuentaElIntentoYBorraElError() {
        Notificacion enviada = nueva.fallida("Sin conexión", POLITICA, AHORA).enviada(AHORA);

        assertThat(enviada.envio())
                .isEqualTo(new Envio(EstadoEnvio.ENVIADA, 2, AHORA, null, null, AHORA));
    }

    @Test
    void aplazarNoGastaUnIntentoYDescartarEsDefinitivo() {
        assertThat(nueva.aplazar("Users caído", POLITICA, AHORA).envio()).isEqualTo(new Envio(
                EstadoEnvio.PENDIENTE, 0, null, AHORA.plusSeconds(10), "Users caído", null));
        assertThat(nueva.descartar("Sin cuenta").envio()).isEqualTo(new Envio(
                EstadoEnvio.FALLIDA, 0, null, null, "Sin cuenta", null));
    }

    @Test
    void apartarlaPosponeElIntentoDeOtraInstancia() {
        assertThat(nueva.apartar(POLITICA, AHORA).envio().proximoIntentoEn())
                .isEqualTo(AHORA.plusSeconds(120));
    }

    @Test
    void soloSeReintentaUnaFallida() {
        Notificacion reintentada = nueva.descartar("Sin cuenta").reintentar(AHORA);

        assertThat(reintentada.envio()).isEqualTo(new Envio(
                EstadoEnvio.PENDIENTE, 0, null, AHORA, "Sin cuenta", null));
        assertThatExceptionOfType(NotificationNotRetryableException.class)
                .isThrownBy(() -> nueva.reintentar(AHORA));
        assertThatExceptionOfType(NotificationNotRetryableException.class)
                .isThrownBy(() -> nueva.enviada(AHORA).reintentar(AHORA));
    }

    @Test
    void unaEnviadaYaNoCambia() {
        Notificacion enviada = nueva.enviada(AHORA);

        assertThatIllegalStateException().isThrownBy(() -> enviada.enviada(AHORA));
        assertThatIllegalStateException()
                .isThrownBy(() -> enviada.fallida("Tarde", POLITICA, AHORA));
        assertThatIllegalStateException().isThrownBy(() -> enviada.apartar(POLITICA, AHORA));
    }

    @Test
    void sinCorreoNoSePuedeEnviar() {
        Notificacion sinCorreo = Ejemplos.pendiente(Destinatario.porCui(CUI));

        assertThatIllegalStateException().isThrownBy(() -> sinCorreo.enviada(AHORA));
        assertThat(sinCorreo.conCorreo(CORREO).destinatario())
                .isEqualTo(new Destinatario(CUI, CORREO));
        assertThatIllegalArgumentException().isThrownBy(() -> new Destinatario(null, null));
    }

    @Test
    void losDatosPersonalesNoLleganALosLogs() {
        assertThat(nueva.toString() + nueva.destinatario()).doesNotContain(CORREO);
    }
}
