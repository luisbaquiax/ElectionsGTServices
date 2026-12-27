package com.luisbaquiax.notificationservice.modules.notifications.usecases;

import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Contenido;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Destinatario;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Origen;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.TipoNotificacion;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarcandidatura.application.NotificarCandidaturaCommand;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarcandidatura.application.NotificarCandidaturaUseCase;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarcuenta.application.NotificarCuentaCommand;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarcuenta.application.NotificarCuentaUseCase;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarempadronamiento.application.NotificarEmpadronamientoCommand;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarempadronamiento.application.NotificarEmpadronamientoUseCase;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarpartido.application.NotificarPartidoCommand;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarpartido.application.NotificarPartidoUseCase;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarrevision.application.NotificarRevisionCommand;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.notificarrevision.application.NotificarRevisionUseCase;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.time.Clock;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;

import static com.luisbaquiax.notificationservice.modules.notifications.Ejemplos.AHORA;
import static com.luisbaquiax.notificationservice.modules.notifications.Ejemplos.CORREO;
import static com.luisbaquiax.notificationservice.modules.notifications.Ejemplos.CUI;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/** Qué guarda cada evento: destinatario, estado informado, asunto y datos de la plantilla. */
class NotificarUseCasesTest {

    private static final String FECHA = "10/01/2027 12:00 (hora de Guatemala)";
    private static final Origen ORIGEN = new Origen(UUID.randomUUID(), "traza-1");

    private final INotificacionRepository notificaciones = mock(INotificacionRepository.class);
    private final Clock reloj = Clock.fixed(AHORA, ZoneOffset.UTC);

    @Test
    void cuentaRegistrada() {
        new NotificarCuentaUseCase(notificaciones, reloj)
                .ejecutar(new NotificarCuentaCommand(ORIGEN, 7, CORREO, AHORA));

        comprobar(
                Destinatario.porCorreo(CORREO), TipoNotificacion.CUENTA, 7, "REGISTRADO", null,
                "Cuenta registrada", Map.of("fecha", FECHA));
    }

    @Test
    void partidoNuevoYCorregido() {
        partido(null);
        comprobar(
                Destinatario.porCui(CUI), TipoNotificacion.PARTIDO, 5, "PENDIENTE", null,
                "Solicitud de partido recibida",
                Map.of("tramite", "partido", "nombre", "Alianza", "siglas", "ALI", "fecha", FECHA));

        Mockito.clearInvocations(notificaciones);
        partido("OBSERVADO");
        assertThat(guardada().contenido().asunto()).isEqualTo("Corrección de partido recibida");
        assertThat(guardada().contenido().datos()).containsEntry("anterior", "OBSERVADO");
    }

    @Test
    void candidaturaPresidencialYAlcaldiaCorregida() {
        candidatura("PRESIDENCIA", null, null);
        comprobar(
                Destinatario.porCui(CUI), TipoNotificacion.CANDIDATURA, 9, "PENDIENTE", null,
                "Solicitud de candidatura recibida",
                Map.of("tramite", "candidatura", "nombre", "Ana Pérez", "cargo", "Presidencia",
                        "fecha", FECHA));

        Mockito.clearInvocations(notificaciones);
        candidatura("ALCALDIA", "0101", "OBSERVADO");
        assertThat(guardada().contenido().asunto())
                .isEqualTo("Corrección de candidatura recibida");
        assertThat(guardada().contenido().datos())
                .containsEntry("cargo", "Alcaldía")
                .containsEntry("municipio", "0101")
                .containsEntry("anterior", "OBSERVADO");
    }

    @Test
    void revisionDePartidoYDeCandidatura() {
        revision(TipoNotificacion.PARTIDO, "OBSERVADO", "Logotipo ilegible");
        comprobar(
                Destinatario.porCui(CUI), TipoNotificacion.PARTIDO, 5,
                "OBSERVADO", "Logotipo ilegible", "Solicitud de partido: OBSERVADO",
                Map.of("tramite", "partido", "nombre", "Alianza", "fecha", FECHA));

        Mockito.clearInvocations(notificaciones);
        revision(TipoNotificacion.CANDIDATURA, "APROBADO", null);
        assertThat(guardada().tramite()).isEqualTo(TipoNotificacion.CANDIDATURA);
        assertThat(guardada().contenido().asunto())
                .isEqualTo("Solicitud de candidatura: APROBADO");
    }

    @Test
    void empadronamientoConfirmado() {
        new NotificarEmpadronamientoUseCase(notificaciones, reloj)
                .ejecutar(new NotificarEmpadronamientoCommand(
                        ORIGEN, 3, CUI, "Elección 2027", "Escuela", "Zona 1", "M-2", AHORA));

        comprobar(
                Destinatario.porCui(CUI), TipoNotificacion.EMPADRONAMIENTO, 3, "REGISTRADO", null,
                "Empadronamiento confirmado",
                Map.of("eleccion", "Elección 2027", "centro", "Escuela", "direccion", "Zona 1",
                        "mesa", "M-2", "fecha", FECHA));
    }

    private void partido(String anterior) {
        new NotificarPartidoUseCase(notificaciones, reloj).ejecutar(new NotificarPartidoCommand(
                ORIGEN, 5, "Alianza", "ALI", CUI, anterior, AHORA));
    }

    private void candidatura(String cargo, String municipio, String anterior) {
        new NotificarCandidaturaUseCase(notificaciones, reloj)
                .ejecutar(new NotificarCandidaturaCommand(
                        ORIGEN, 9, "Ana Pérez", cargo, municipio, CUI, anterior, AHORA));
    }

    private void revision(TipoNotificacion tramite, String estado, String motivo) {
        new NotificarRevisionUseCase(notificaciones, reloj).ejecutar(new NotificarRevisionCommand(
                ORIGEN, tramite, 5, "Alianza", CUI, estado, motivo, AHORA));
    }

    private void comprobar(
            Destinatario destinatario,
            TipoNotificacion tramite,
            long referencia,
            String estado,
            String motivo,
            String asunto,
            Map<String, String> datos) {

        assertThat(guardada()).isEqualTo(Notificacion.pendiente(
                ORIGEN, destinatario, tramite, referencia, estado, motivo,
                new Contenido(asunto, datos), AHORA));
    }

    private Notificacion guardada() {
        ArgumentCaptor<Notificacion> guardada = ArgumentCaptor.forClass(Notificacion.class);
        verify(notificaciones).guardar(guardada.capture());
        return guardada.getValue();
    }
}
