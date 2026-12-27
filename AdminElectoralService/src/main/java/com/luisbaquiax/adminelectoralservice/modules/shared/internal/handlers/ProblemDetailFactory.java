package com.luisbaquiax.adminelectoralservice.modules.shared.internal.handlers;

import com.luisbaquiax.adminelectoralservice.modules.shared.internal.config.web.FiltroTraza;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;

import java.net.URI;

/** Construye el cuerpo de toda respuesta de error: handler global, 401 y 403. */
@Component
public class ProblemDetailFactory {

    private static final String TYPE_PREFIX = "urn:electionsgt:problema:";

    public ProblemDetail create(
            HttpStatusCode status,
            String code,
            String detail,
            HttpServletRequest request) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        return complete(problem, code, request);
    }

    /** Agrega código, ruta y traza a un problema, también a los creados por Spring MVC. */
    public ProblemDetail complete(
            ProblemDetail problem,
            String code,
            HttpServletRequest request) {

        problem.setType(URI.create(TYPE_PREFIX + code));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("codigo", code);
        String traceId = MDC.get(FiltroTraza.CLAVE_MDC);
        if (traceId != null)
            problem.setProperty("traceId", traceId);
        return problem;
    }
}
