package com.luisbaquiax.notificationservice.modules.notifications.usecases.listar.application;

import com.luisbaquiax.notificationservice.modules.notifications.Ejemplos;
import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Contenido;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Destinatario;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Envio;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Origen;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.TipoNotificacion;
import com.luisbaquiax.notificationservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.notificationservice.modules.shared.application.api.pagination.SolicitudPagina;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.luisbaquiax.notificationservice.modules.notifications.Ejemplos.CORREO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ListarNotificacionesUseCaseTest {

    private final INotificacionRepository notificaciones = mock(INotificacionRepository.class);

    @Test
    void listaPorEstado() {
        Notificacion guardada = new Notificacion(
                40L,
                new Origen(UUID.randomUUID(), null),
                Destinatario.porCorreo(CORREO),
                TipoNotificacion.PARTIDO,
                5,
                "APROBADO",
                null,
                new Contenido("Asunto", Map.of()),
                new Envio(EstadoEnvio.FALLIDA, 3, Ejemplos.AHORA, null, "Sin conexión", null),
                Ejemplos.AHORA);
        SolicitudPagina pagina = new SolicitudPagina(0, 20);
        when(notificaciones.listar(EstadoEnvio.FALLIDA, pagina))
                .thenReturn(new Pagina<>(List.of(guardada), 0, 20, 1));

        Pagina<ListarNotificacionesResult> resultado =
                new ListarNotificacionesUseCase(notificaciones)
                        .ejecutar(new ListarNotificacionesQuery(EstadoEnvio.FALLIDA, pagina));

        assertThat(resultado.total()).isEqualTo(1);
        assertThat(resultado.contenido().getFirst().destinatario()).isEqualTo(CORREO);
        assertThat(resultado.contenido().getFirst().intentos()).isEqualTo(3);
    }
}
