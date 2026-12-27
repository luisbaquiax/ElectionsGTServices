package com.luisbaquiax.adminelectoralservice.modules.shared.internal.config.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/** Asigna a cada petición una traza que aparece en los logs, los errores y los eventos. */
public class FiltroTraza extends OncePerRequestFilter {

    public static final String CABECERA = "X-Correlation-Id";

    /** La misma clave que usa la librería de eventos. */
    public static final String CLAVE_MDC = "traceId";

    private static final Logger LOG = LoggerFactory.getLogger(FiltroTraza.class);

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {

        String traceId = leer(request.getHeader(CABECERA));
        MDC.put(CLAVE_MDC, traceId);
        response.setHeader(CABECERA, traceId);
        long inicio = System.nanoTime();
        try {
            chain.doFilter(request, response);
        } finally {
            registrar(request, response, inicio);
            MDC.remove(CLAVE_MDC);
        }
    }

    /** Una línea por petición. Sin parámetros, cuerpo ni usuario: podrían llevar datos personales. */
    private static void registrar(
            HttpServletRequest request,
            HttpServletResponse response,
            long inicio) {

        if (request.getRequestURI().startsWith("/actuator"))
            return;
        LOG.info("{} {} -> {} ({} ms)",
                request.getMethod(),
                request.getRequestURI(),
                response.getStatus(),
                (System.nanoTime() - inicio) / 1_000_000);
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
