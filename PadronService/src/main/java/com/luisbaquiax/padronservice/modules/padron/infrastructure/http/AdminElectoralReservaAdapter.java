package com.luisbaquiax.padronservice.modules.padron.infrastructure.http;

import com.luisbaquiax.padronservice.modules.padron.application.port.out.IReservaMesa;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.DeadlineExpiredException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ElectionStateNotAllowedException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.NoCapacityException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ReservationRejectedException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ReservationTimeoutException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ReservationUnavailableException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ReservationsSuspendedException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ResidenceWithoutCentersException;
import com.luisbaquiax.padronservice.modules.padron.domain.models.MesaReservada;
import com.luisbaquiax.padronservice.modules.shared.application.api.errors.ElectionsException;
import com.luisbaquiax.padronservice.modules.shared.application.api.errors.ExternalServiceException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.ConnectException;
import java.net.http.HttpTimeoutException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * Llama directamente a AdminElectoralService, por su nombre en Eureka y con la credencial de
 * servicio. Los reintentos van por fuera del circuito: cada intento cuenta y, si el circuito se
 * abre, no se insiste. Ambos se configuran en {@code resilience4j.*.instances.reservas}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
class AdminElectoralReservaAdapter implements IReservaMesa {

    private static final String RESILIENCIA = "reservas";
    private static final String RESERVA =
            "http://admin-electoral-service/internal/reservas/{sagaId}";

    private final RestClient clienteInterno;
    private final CircuitBreakerRegistry circuitos;
    private final RetryRegistry reintentos;

    @PostConstruct
    void avisarCambiosDelCircuito() {
        circuitos.circuitBreaker(RESILIENCIA)
                .getEventPublisher()
                .onStateTransition(evento ->
                        log.warn("Circuito {}: {}",
                                RESILIENCIA,
                                evento.getStateTransition()));
    }

    @Override
    public MesaReservada reservar(UUID sagaId, long eleccionId, String municipio) {
        ReservaRequest solicitud = new ReservaRequest(eleccionId, municipio);
        // Con un intento sin respuesta, el resultado es incierto aunque el último diga otra cosa.
        AtomicReference<RuntimeException> sinRespuesta = new AtomicReference<>();
        Supplier<MesaReservada> conCircuito = CircuitBreaker.decorateSupplier(
                circuitos.circuitBreaker(RESILIENCIA),
                () -> intentar(sagaId, solicitud, sinRespuesta));
        try {
            return Retry.decorateSupplier(reintentos.retry(RESILIENCIA), conCircuito).get();
        } catch (RuntimeException ex) {
            throw sinRespuesta.get() == null ? rechazada(ex) : incierta(sinRespuesta.get());
        }
    }

    @Override
    public void liberar(UUID sagaId) {
        // Fuera del circuito: la compensación debe completarse y tiene sus propios reintentos.
        clienteInterno.delete()
                .uri(RESERVA, sagaId)
                .retrieve()
                .toBodilessEntity();
    }

    private MesaReservada intentar(
            UUID sagaId,
            ReservaRequest solicitud,
            AtomicReference<RuntimeException> sinRespuesta) {

        try {
            return pedir(sagaId, solicitud);
        } catch (HttpClientErrorException ex) {
            throw ex;
        } catch (IllegalStateException ex) {
            // El balanceador no encontró instancias en Eureka: equivale a una conexión rechazada.
            ResourceAccessException caido = new ResourceAccessException(
                    "AdminElectoralService no está disponible",
                    new ConnectException(ex.getMessage()));
            sinRespuesta.set(caido);
            throw caido;
        } catch (RuntimeException ex) {
            sinRespuesta.set(ex);
            throw ex;
        }
    }

    private MesaReservada pedir(UUID sagaId, ReservaRequest solicitud) {
        ReservaResponse reserva = clienteInterno.put()
                .uri(RESERVA, sagaId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(solicitud)
                .retrieve()
                .body(ReservaResponse.class);
        if (reserva == null || !reserva.completa())
            throw new ReservationUnavailableException(null);
        return new MesaReservada(
                reserva.mesaId(),
                reserva.mesa(),
                reserva.centro(),
                reserva.nombreCentro(),
                reserva.direccion());
    }

    private static ExternalServiceException incierta(RuntimeException ex) {
        return ex.getCause() instanceof HttpTimeoutException
                ? new ReservationTimeoutException(ex)
                : new ReservationUnavailableException(ex);
    }

    /**
     * Ningún intento quedó sin respuesta: no hay ningún lugar reservado.
     */
    private static ElectionsException rechazada(RuntimeException ex) {
        if (ex instanceof CallNotPermittedException)
            return new ReservationsSuspendedException(ex);
        return switch (codigo(ex)) {
            case NoCapacityException.CODE -> new NoCapacityException();
            case ResidenceWithoutCentersException.CODE -> new ResidenceWithoutCentersException();
            case DeadlineExpiredException.CODE -> new DeadlineExpiredException();
            case ElectionStateNotAllowedException.CODE -> new ElectionStateNotAllowedException();
            case ElectionNotFoundException.CODE -> new ElectionNotFoundException();
            default -> new ReservationRejectedException(ex);
        };
    }

    private static String codigo(RuntimeException ex) {
        if (!(ex instanceof HttpClientErrorException respuesta))
            return "";
        try {
            ProblemaResponse problema = respuesta.getResponseBodyAs(ProblemaResponse.class);
            return problema == null || problema.codigo() == null ? "" : problema.codigo();
        } catch (RestClientException _) {
            return "";
        }
    }
}
