package com.luisbaquiax.notificationservice.modules.notifications.usecases.reintentar.application;

import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.notificationservice.modules.notifications.domain.exceptions.NotificationNotFoundException;
import com.luisbaquiax.notificationservice.modules.notifications.domain.exceptions.NotificationNotRetryableException;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Contenido;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Destinatario;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Envio;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Origen;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.TipoNotificacion;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static com.luisbaquiax.notificationservice.modules.notifications.Ejemplos.AHORA;
import static com.luisbaquiax.notificationservice.modules.notifications.Ejemplos.CORREO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReintentarNotificacionUseCaseTest {

    private final INotificacionRepository notificaciones = mock(INotificacionRepository.class);
    private final ReintentarNotificacionUseCase reintentar = new ReintentarNotificacionUseCase(
            notificaciones, Clock.fixed(AHORA, ZoneOffset.UTC));
    private final Notificacion guardada = new Notificacion(
            4L,
            new Origen(UUID.randomUUID(), null),
            Destinatario.porCorreo(CORREO),
            TipoNotificacion.PARTIDO,
            5,
            "APROBADO",
            null,
            new Contenido("Asunto", Map.of()),
            new Envio(EstadoEnvio.PENDIENTE, 2, AHORA, AHORA, "Sin conexión", null),
            AHORA);

    @Test
    void unaFallidaVuelveAPendiente() {
        when(notificaciones.bloquear(4)).thenReturn(Optional.of(guardada.descartar("Falló")));
        when(notificaciones.guardar(any())).thenAnswer(llamada -> llamada.getArgument(0));

        ReintentarNotificacionResult result = ejecutar();

        assertThat(result.estado()).isEqualTo(EstadoEnvio.PENDIENTE);
        assertThat(result.intentos()).isZero();
        assertThat(result.proximoIntentoEn()).isEqualTo(AHORA);
    }

    @Test
    void rechazaLaQueNoEstaFallidaOLaInexistente() {
        when(notificaciones.bloquear(4)).thenReturn(Optional.of(guardada), Optional.empty());

        assertThatExceptionOfType(NotificationNotRetryableException.class)
                .isThrownBy(this::ejecutar);
        assertThatExceptionOfType(NotificationNotFoundException.class)
                .isThrownBy(this::ejecutar);
        verify(notificaciones, never()).guardar(any());
    }

    private ReintentarNotificacionResult ejecutar() {
        return reintentar.ejecutar(new ReintentarNotificacionCommand(4));
    }
}
