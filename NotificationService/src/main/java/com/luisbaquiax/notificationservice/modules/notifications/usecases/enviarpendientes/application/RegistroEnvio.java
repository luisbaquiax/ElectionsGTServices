package com.luisbaquiax.notificationservice.modules.notifications.usecases.enviarpendientes.application;

import com.luisbaquiax.notificationservice.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Envio;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.notificationservice.modules.notifications.domain.services.PoliticaEnvio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

/** Las dos transacciones cortas del envío: antes y después de llamar a otros sistemas. */
@Slf4j
@Component
@RequiredArgsConstructor
class RegistroEnvio {

    private final INotificacionRepository notificaciones;
    private final PoliticaEnvio politica;
    private final Clock reloj;

    /** Al confirmar, otra instancia ya no la toma mientras dure la reserva. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Optional<Notificacion> apartarSiguiente() {
        Instant ahora = reloj.instant();
        return notificaciones.bloquearSiguiente(ahora)
                .map(notificacion -> notificaciones.guardar(
                        notificacion.apartar(politica, ahora)));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void guardar(Notificacion notificacion) {
        notificaciones.guardar(notificacion);
        Envio envio = notificacion.envio();
        if (envio.estado() != EstadoEnvio.ENVIADA)
            log.warn("Notificación {} sin enviar, estado {}, intentos {}: {}",
                    notificacion.id(), envio.estado(), envio.intentos(), envio.ultimoError());
    }
}
