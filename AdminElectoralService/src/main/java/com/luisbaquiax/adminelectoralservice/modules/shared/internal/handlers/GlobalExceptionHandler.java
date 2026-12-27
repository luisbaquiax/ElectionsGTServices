package com.luisbaquiax.adminelectoralservice.modules.shared.internal.handlers;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ElectionsException;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ErrorType;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ExternalServiceException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

/** Único lugar donde los errores de la aplicación se traducen a HTTP. */
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final ProblemDetailFactory problemFactory;

    @ExceptionHandler(ElectionsException.class)
    public ResponseEntity<ProblemDetail> handleElectionsException(
            ElectionsException ex,
            HttpServletRequest request) {

        HttpStatus status = toHttpStatus(ex.getType());
        HttpHeaders headers = new HttpHeaders();

        if (ex instanceof ExternalServiceException external) {
            LOG.warn("Fallo de servicio externo: {}", ex.getCode(), ex);
            external.getRetryAfter().ifPresent(wait -> headers.set(
                    HttpHeaders.RETRY_AFTER,
                    String.valueOf(wait.toSeconds())));
        }
        return respond(status, headers, ex.getCode(), ex.getMessage(), request);
    }

    /** Se relanzan para que los atiendan los handlers de seguridad (401 y 403). */
    @ExceptionHandler({AccessDeniedException.class, AuthenticationException.class})
    public void rethrowSecurityException(RuntimeException ex) {
        throw ex;
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpected(
            Exception ex,
            HttpServletRequest request) {

        LOG.error("Error interno no controlado", ex);
        return respond(
                HttpStatus.INTERNAL_SERVER_ERROR,
                new HttpHeaders(),
                "error-interno",
                "Ocurrió un error interno. Intente de nuevo más tarde.",
                request);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        ProblemDetail problem = problemFactory.create(
                status,
                "validacion",
                "Uno o más campos no son válidos.",
                servletRequest(request));
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.putIfAbsent(
                        error.getField(),
                        error.getDefaultMessage()));
        problem.setProperty("errores", errors);
        return super.handleExceptionInternal(ex, problem, headers, status, request);
    }

    /** Completa los errores de Spring MVC y conserva sus cabeceras, como Allow en un 405. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex,
            Object body,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        ResponseEntity<Object> response =
                super.handleExceptionInternal(ex, body, headers, status, request);
        if (response != null && response.getBody() instanceof ProblemDetail problem)
            problemFactory.complete(problem, mvcCode(status), servletRequest(request));
        return response;
    }

    private ResponseEntity<ProblemDetail> respond(
            HttpStatus status,
            HttpHeaders headers,
            String code,
            String detail,
            HttpServletRequest request) {

        return ResponseEntity.status(status)
                .headers(headers)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problemFactory.create(status, code, detail, request));
    }

    private static HttpServletRequest servletRequest(WebRequest request) {
        return ((ServletWebRequest) request).getRequest();
    }

    private static HttpStatus toHttpStatus(ErrorType type) {
        return switch (type) {
            case VALIDATION -> HttpStatus.BAD_REQUEST;
            case UNAUTHENTICATED -> HttpStatus.UNAUTHORIZED;
            case FORBIDDEN -> HttpStatus.FORBIDDEN;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT -> HttpStatus.CONFLICT;
            case BUSINESS_RULE -> HttpStatus.UNPROCESSABLE_CONTENT;
            case EXTERNAL_SERVICE_UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;
            case EXTERNAL_SERVICE_TIMEOUT -> HttpStatus.GATEWAY_TIMEOUT;
        };
    }

    private static String mvcCode(HttpStatusCode status) {
        return switch (status.value()) {
            case 400 -> "solicitud-invalida";
            case 404 -> "recurso-no-encontrado";
            case 405 -> "metodo-no-permitido";
            case 406 -> "formato-no-disponible";
            case 413 -> "contenido-demasiado-grande";
            case 415 -> "tipo-de-contenido-no-soportado";
            default -> status.is5xxServerError() ? "error-interno" : "solicitud-rechazada";
        };
    }
}
