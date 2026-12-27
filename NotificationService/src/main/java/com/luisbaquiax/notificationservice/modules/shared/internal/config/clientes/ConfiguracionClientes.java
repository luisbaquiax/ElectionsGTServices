package com.luisbaquiax.notificationservice.modules.shared.internal.config.clientes;

import com.luisbaquiax.notificationservice.modules.shared.internal.config.web.FiltroTraza;
import org.slf4j.MDC;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.cloud.client.loadbalancer.LoadBalancerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.retry.RetryPolicy;
import org.springframework.core.retry.RetryTemplate;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;

@Configuration
@EnableConfigurationProperties(PropiedadesClientes.class)
class ConfiguracionClientes {

    /**
     * Cliente para llamar a otros servicios por su nombre en Eureka, por ejemplo
     * {@code http://users-service/internal/...}. Agrega la credencial de servicio y la traza.
     *
     * <p>No usarlo para RENAP ni otros sistemas externos: recibirían la credencial interna.
     */
    @Bean
    RestClient clienteInterno(
            LoadBalancerClient balanceador,
            TokenServicio token,
            PropiedadesClientes propiedades) {

        JdkClientHttpRequestFactory conexiones = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder()
                        .version(HttpClient.Version.HTTP_1_1)
                        .connectTimeout(propiedades.tiempoConexion())
                        .build());
        conexiones.setReadTimeout(propiedades.tiempoRespuesta());
        return RestClient.builder()
                .requestFactory(conexiones)
                .requestInterceptor(credenciales(token))
                .requestInterceptor(new LoadBalancerInterceptor(balanceador))
                .build();
    }

    /**
     * Solo repite ante fallos transitorios: 503, tiempo agotado o conexión rechazada. Un 400, 401,
     * 403, 404 o 409 es una respuesta definitiva. Usarlo solo con llamadas idempotentes.
     */
    @Bean
    RetryTemplate reintentosInternos(PropiedadesClientes propiedades) {
        return new RetryTemplate(RetryPolicy.builder()
                .maxRetries(propiedades.reintentos())
                .delay(propiedades.esperaReintento())
                .multiplier(2)
                .includes(
                        ResourceAccessException.class,
                        HttpServerErrorException.ServiceUnavailable.class)
                .build());
    }

    private static ClientHttpRequestInterceptor credenciales(TokenServicio token) {
        return (peticion, cuerpo, ejecucion) -> {
            peticion.getHeaders().setBearerAuth(token.emitir());
            String traceId = MDC.get(FiltroTraza.CLAVE_MDC);
            if (traceId != null)
                peticion.getHeaders().set(FiltroTraza.CABECERA, traceId);
            return ejecucion.execute(peticion, cuerpo);
        };
    }
}
