package com.luisbaquiax.notificationservice.modules.notifications.usecases.enviarpendientes.application;

import com.luisbaquiax.notificationservice.modules.notifications.Ejemplos;
import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.IContactoLookup;
import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.ICorreoSender;
import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.IPlantillaCorreo;
import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.ResultadoEnvio;
import com.luisbaquiax.notificationservice.modules.notifications.domain.exceptions.UsersUnavailableException;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Destinatario;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Envio;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Mensaje;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Notificacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.ZoneOffset;
import java.util.Optional;

import static com.luisbaquiax.notificationservice.modules.notifications.Ejemplos.AHORA;
import static com.luisbaquiax.notificationservice.modules.notifications.Ejemplos.CORREO;
import static com.luisbaquiax.notificationservice.modules.notifications.Ejemplos.CUI;
import static com.luisbaquiax.notificationservice.modules.notifications.Ejemplos.POLITICA;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class EnviarPendientesUseCaseTest {

    private static final Mensaje MENSAJE = new Mensaje("Asunto", "<p>Hola</p>");

    private final INotificacionRepository notificaciones = mock(INotificacionRepository.class);
    private final IContactoLookup contactos = mock(IContactoLookup.class);
    private final IPlantillaCorreo plantillas = mock(IPlantillaCorreo.class);
    private final ICorreoSender correo = mock(ICorreoSender.class);
    private final Clock reloj = Clock.fixed(AHORA, ZoneOffset.UTC);
    private final EnviarPendientesUseCase enviar = new EnviarPendientesUseCase(
            contactos,
            plantillas,
            correo,
            new RegistroEnvio(notificaciones, POLITICA, reloj),
            POLITICA,
            reloj);

    @BeforeEach
    void preparar() {
        when(notificaciones.guardar(any())).thenAnswer(llamada -> llamada.getArgument(0));
        when(plantillas.llenar(any())).thenReturn(MENSAJE);
        when(correo.enviar(any(), any())).thenReturn(ResultadoEnvio.correcto());
    }

    @Test
    void pideElCorreoPorCuiYEnvia() {
        when(contactos.buscarCorreo(CUI)).thenReturn(Optional.of(CORREO));

        Notificacion resultado = procesar(Destinatario.porCui(CUI));

        verify(correo).enviar(CORREO, MENSAJE);
        assertThat(resultado.envio().estado()).isEqualTo(EstadoEnvio.ENVIADA);
        assertThat(resultado.destinatario().correo()).isEqualTo(CORREO);
    }

    @Test
    void noConsultaUsersSiYaTieneElCorreo() {
        procesar(Destinatario.porCorreo(CORREO));

        verifyNoInteractions(contactos);
        verify(correo).enviar(CORREO, MENSAJE);
    }

    @Test
    void siUsersNoRespondeSiguePendienteSinGastarIntento() {
        when(contactos.buscarCorreo(CUI)).thenThrow(new UsersUnavailableException(null));

        Envio envio = procesar(Destinatario.porCui(CUI)).envio();

        assertThat(envio.estado()).isEqualTo(EstadoEnvio.PENDIENTE);
        assertThat(envio.intentos()).isZero();
        assertThat(envio.proximoIntentoEn()).isAfter(AHORA);
        verify(correo, never()).enviar(any(), any());
    }

    @Test
    void sinCuentaQuedaFallidaSinReintentar() {
        when(contactos.buscarCorreo(CUI)).thenReturn(Optional.empty());

        assertThat(procesar(Destinatario.porCui(CUI)).envio().estado())
                .isEqualTo(EstadoEnvio.FALLIDA);
        verify(correo, never()).enviar(any(), any());
    }

    @Test
    void unFalloDelServidorProgramaOtroIntento() {
        when(correo.enviar(any(), any())).thenReturn(ResultadoEnvio.fallido("Sin conexión"));

        Envio envio = procesar(Destinatario.porCorreo(CORREO)).envio();

        assertThat(envio.estado()).isEqualTo(EstadoEnvio.PENDIENTE);
        assertThat(envio.intentos()).isEqualTo(1);
        assertThat(envio.ultimoError()).isEqualTo("Sin conexión");
    }

    @Test
    void unaPlantillaInvalidaTambienSeRegistra() {
        when(plantillas.llenar(any())).thenThrow(new IllegalStateException("plantilla"));

        assertThat(procesar(Destinatario.porCorreo(CORREO)).envio().ultimoError())
                .contains("No se pudo generar");
        verify(correo, never()).enviar(any(), any());
    }

    @Test
    void unCicloNoSuperaElLote() {
        when(notificaciones.bloquearSiguiente(AHORA)).thenAnswer(_ ->
                Optional.of(Ejemplos.pendiente(Destinatario.porCorreo(CORREO))));

        enviar.ejecutar();

        verify(correo, times(POLITICA.lote())).enviar(any(), any());
    }

    private Notificacion procesar(Destinatario destinatario) {
        when(notificaciones.bloquearSiguiente(AHORA))
                .thenReturn(Optional.of(Ejemplos.pendiente(destinatario)))
                .thenReturn(Optional.empty());
        enviar.ejecutar();
        ArgumentCaptor<Notificacion> guardadas = ArgumentCaptor.forClass(Notificacion.class);
        verify(notificaciones, times(2)).guardar(guardadas.capture());
        return guardadas.getValue();
    }
}
