package com.luisbaquiax.adminelectoralservice.modules.shared.internal.config.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/** Asigna a cada petición una traza que aparece en los logs, los errores y los eventos. */
public class FiltroTraza extends OncePerRequestFilter {

    public static final String CABECERA = "X-Correlation-Id";

    /** La misma clave que usa la librería de eventos. */
    public static final String CLAVE_MDC = "traceId";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {

        String traceId = leer(request.getHeader(CABECERA));
        MDC.put(CLAVE_MDC, traceId);
        response.setHeader(CABECERA, traceId);
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(CLAVE_MDC);
        }
    }

    /** Solo acepta UUID: un valor libre del cliente podría falsificar líneas de log. */
    private static String leer(String valor) {
        if (valor != null) {
            try {
                return UUID.fromString(valor.trim()).toString();
            } catch (IllegalArgumentException ignorado) {
                // No es un UUID: se genera uno nuevo.
            }
        }
        return UUID.randomUUID().toString();
    }
}
