package com.luisbaquiax.gateway.handlers;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;

import java.net.URI;

/** Construye el cuerpo de los errores propios del Gateway. */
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
        return problem;
    }
}
