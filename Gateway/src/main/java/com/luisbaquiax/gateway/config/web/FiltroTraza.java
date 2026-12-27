package com.luisbaquiax.gateway.config.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

/** Asigna una traza a cada petición y la reenvía al servicio de destino. */
public class FiltroTraza extends OncePerRequestFilter {

    public static final String CABECERA = "X-Correlation-Id";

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
            chain.doFilter(
                    new PeticionConTraza(request, traceId),
                    new RespuestaConUnaTraza(response));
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

    /** Sustituye la cabecera del cliente por la traza ya validada. */
    private static class PeticionConTraza extends HttpServletRequestWrapper {

        private final String traceId;

        PeticionConTraza(HttpServletRequest request, String traceId) {
            super(request);
            this.traceId = traceId;
        }

        @Override
        public String getHeader(String nombre) {
            return CABECERA.equalsIgnoreCase(nombre) ? traceId : super.getHeader(nombre);
        }

        @Override
        public Enumeration<String> getHeaders(String nombre) {
            return CABECERA.equalsIgnoreCase(nombre)
                    ? Collections.enumeration(Set.of(traceId))
                    : super.getHeaders(nombre);
        }

        @Override
        public Enumeration<String> getHeaderNames() {
            Set<String> nombres = new LinkedHashSet<>(Collections.list(super.getHeaderNames()));
            nombres.removeIf(CABECERA::equalsIgnoreCase);
            nombres.add(CABECERA);
            return Collections.enumeration(nombres);
        }
    }

    /** El servicio también responde la cabecera: sin esto llegaría dos veces al cliente. */
    private static class RespuestaConUnaTraza extends HttpServletResponseWrapper {

        RespuestaConUnaTraza(HttpServletResponse response) {
            super(response);
        }

        @Override
        public void addHeader(String nombre, String valor) {
            if (!CABECERA.equalsIgnoreCase(nombre))
                super.addHeader(nombre, valor);
        }
    }
}
