package com.luisbaquiax.gateway;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repetir una escritura, como un voto o un empadronamiento, la ejecutaría dos veces.
 * Usa un puerto real: con MockMvc el cliente no repite y el error no se nota.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "eureka.client.enabled=false",
        "app.seguridad.jwt.secreto=" + SinReintentosTest.SECRETO
})
class SinReintentosTest {

    static final String SECRETO = "secreto-solo-para-pruebas-de-32-bytes";
    private static final AtomicInteger LLAMADAS = new AtomicInteger();
    private static final HttpServer SERVICIO = iniciar();

    @LocalServerPort
    private int puerto;

    @DynamicPropertySource
    static void instancias(DynamicPropertyRegistry registro) {
        registro.add(
                "spring.cloud.discovery.client.simple.instances.voting-service[0].uri",
                () -> "http://localhost:" + SERVICIO.getAddress().getPort());
    }

    @AfterAll
    static void detener() {
        SERVICIO.stop(0);
    }

    @Test
    void un503DelServicioLlegaUnaSolaVez() throws Exception {
        HttpRequest peticion = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + puerto + "/api/v1/elecciones/EG-2027/votos"))
                .header("Authorization", "Bearer " + token())
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        try (HttpClient cliente = HttpClient.newHttpClient()) {
            assertThat(cliente.send(peticion, HttpResponse.BodyHandlers.ofString()).statusCode())
                    .isEqualTo(503);
        }

        assertThat(LLAMADAS).hasValue(1);
    }

    private static String token() {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("electionsgt")
                .subject("1")
                .issuedAt(ahora)
                .expiresAt(ahora.plusSeconds(60))
                .claim("roles", List.of("CIUDADANO"))
                .build();
        SecretKeySpec clave =
                new SecretKeySpec(SECRETO.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        return new NimbusJwtEncoder(new ImmutableSecret<>(clave))
                .encode(JwtEncoderParameters.from(
                        JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }

    private static HttpServer iniciar() {
        try {
            HttpServer servidor = HttpServer.create(
                    new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            servidor.createContext("/", peticion -> {
                LLAMADAS.incrementAndGet();
                peticion.sendResponseHeaders(503, -1);
                peticion.close();
            });
            servidor.start();
            return servidor;
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }
}
