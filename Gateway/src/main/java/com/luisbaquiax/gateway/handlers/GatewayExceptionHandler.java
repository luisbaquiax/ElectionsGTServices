package com.luisbaquiax.gateway.handlers;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;

/**
 * Traduce los fallos de comunicación con los servicios y las rutas inexistentes. Va antes que el
 * manejador de Spring, que no incluye el código. No reintenta: podría repetir escrituras.
 */
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
@RequiredArgsConstructor
class GatewayExceptionHandler {

    private final ProblemDetailFactory problemFactory;

    /** 504 si se agota el tiempo de conexión o de respuesta; 503 si se rechaza la conexión. */
    @ExceptionHandler(ResourceAccessException.class)
    ProblemDetail handleUnreachableService(
            ResourceAccessException ex,
            HttpServletRequest request) {

        log.warn("Fallo al llamar al servicio de {}: {}", request.getRequestURI(), ex.getMessage());
        if (isTimeout(ex.getCause()))
            return problemFactory.create(
                    HttpStatus.GATEWAY_TIMEOUT,
                    "servicio-sin-respuesta",
                    "El servicio no respondió a tiempo.",
                    request);
        return unavailable(request);
    }

    /**
     * La lanza el balanceador si Eureka no tiene instancias del servicio. Los 5xx que responde un
     * servicio no pasan por aquí: el Gateway los reenvía tal cual.
     */
    @ExceptionHandler(HttpServerErrorException.class)
    ProblemDetail handleMissingInstance(
            HttpServerErrorException ex,
            HttpServletRequest request) {

        log.warn("Sin instancias para {}: {}", request.getRequestURI(), ex.getMessage());
        return unavailable(request);
    }

    /** Ninguna ruta del Gateway coincide. También responde así a /internal/**. */
    @ExceptionHandler(NoResourceFoundException.class)
    ProblemDetail handleMissingRoute(HttpServletRequest request) {
        return problemFactory.create(
                HttpStatus.NOT_FOUND,
                "recurso-no-encontrado",
                "El recurso no existe.",
                request);
    }

    private ProblemDetail unavailable(HttpServletRequest request) {
        return problemFactory.create(
                HttpStatus.SERVICE_UNAVAILABLE,
                "servicio-no-disponible",
                "El servicio no está disponible. Intente más tarde.",
                request);
    }

    private static boolean isTimeout(Throwable cause) {
        return cause instanceof HttpTimeoutException || cause instanceof SocketTimeoutException;
    }
}
