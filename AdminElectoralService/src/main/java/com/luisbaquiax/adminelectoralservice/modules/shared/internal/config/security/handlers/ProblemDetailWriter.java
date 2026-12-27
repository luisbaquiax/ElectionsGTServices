package com.luisbaquiax.adminelectoralservice.modules.shared.internal.config.security.handlers;

import com.luisbaquiax.adminelectoralservice.modules.shared.internal.handlers.ProblemDetailFactory;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** Escribe Problem Details desde los filtros de seguridad. */
@Component
@RequiredArgsConstructor
class ProblemDetailWriter {

    private final JsonMapper jsonMapper;
    private final ProblemDetailFactory problemFactory;

    void write(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpStatus status,
            String code,
            String detail) throws IOException {

        ProblemDetail problem = problemFactory.create(status, code, detail, request);

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(jsonMapper.writeValueAsString(problem));
    }
}
