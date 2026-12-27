package com.luisbaquiax.adminelectoralservice.shared.handlers;

import com.luisbaquiax.adminelectoralservice.shared.config.web.FiltroTraza;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;

import java.net.URI;

/** Construye el cuerpo de toda respuesta de error. */
@Component
public class ProblemDetailFactory {

    private static final String TYPE_PREFIX = "urn:electionsgt:problema:";

    public ProblemDetail create(
            HttpStatus status,
            String code,
            String detail,
            HttpServletRequest request) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create(TYPE_PREFIX + code));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("codigo", code);
        problem.setProperty("traceId", MDC.get(FiltroTraza.CLAVE_MDC));
        return problem;
    }
}
