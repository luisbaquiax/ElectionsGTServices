package com.luisbaquiax.padronservice;

import com.luisbaquiax.padronservice.modules.shared.internal.config.web.FiltroTraza;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

/** Llama por nombre lógico a un servidor local que sustituye al otro servicio. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "app.seguridad.jwt.secreto=secreto-solo-para-pruebas-de-32-bytes"
})
class ClienteInternoTest {

    private static final AtomicReference<Headers> RECIBIDAS = new AtomicReference<>();
    private static final HttpServer SERVIDOR = iniciar();

    @Autowired
    private RestClient clienteInterno;

    @DynamicPropertySource
    static void instancias(DynamicPropertyRegistry registro) {
        registro.add(
                "spring.cloud.discovery.client.simple.instances.admin-electoral-service[0].uri",
                () -> "http://localhost:" + SERVIDOR.getAddress().getPort());
    }

    @AfterAll
    static void detener() {
        SERVIDOR.stop(0);
    }

    @Test
    void resuelveElNombreYEnviaCredencialYTraza() {
        MDC.put(FiltroTraza.CLAVE_MDC, "traza-1");
        try {
            clienteInterno.get()
                    .uri("http://admin-electoral-service/internal/x")
                    .retrieve()
                    .toBodilessEntity();
        } finally {
            MDC.remove(FiltroTraza.CLAVE_MDC);
        }

        assertThat(RECIBIDAS.get().getFirst("Authorization")).startsWith("Bearer ey");
        assertThat(RECIBIDAS.get().getFirst(FiltroTraza.CABECERA)).isEqualTo("traza-1");
    }

    private static HttpServer iniciar() {
        try {
            HttpServer servidor = HttpServer.create(
                    new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            servidor.createContext("/internal/x", peticion -> {
                RECIBIDAS.set(peticion.getRequestHeaders());
                peticion.sendResponseHeaders(204, -1);
                peticion.close();
            });
            servidor.start();
            return servidor;
        } catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
