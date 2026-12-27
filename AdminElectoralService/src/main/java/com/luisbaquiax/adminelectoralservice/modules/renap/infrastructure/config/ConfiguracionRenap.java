package com.luisbaquiax.adminelectoralservice.modules.renap.infrastructure.config;

import com.luisbaquiax.adminelectoralservice.modules.renap.infrastructure.http.RenapCiudadanoAdapter;
import com.luisbaquiax.adminelectoralservice.modules.renap.infrastructure.http.RenapCliente;
import com.luisbaquiax.adminelectoralservice.modules.renap.infrastructure.http.RenapTerritorioAdapter;
import com.luisbaquiax.adminelectoralservice.modules.renap.infrastructure.http.RenapTokenProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;

@Configuration
@EnableConfigurationProperties(PropiedadesRenap.class)
public class ConfiguracionRenap {

    @Bean
    public RenapCliente renapCliente(PropiedadesRenap propiedades) {
        // El cliente del JDK admite el método QUERY; HttpURLConnection no.
        HttpClient clienteHttp = HttpClient.newBuilder()
                .connectTimeout(propiedades.tiempoConexion())
                .build();
        JdkClientHttpRequestFactory fabrica = new JdkClientHttpRequestFactory(clienteHttp);
        fabrica.setReadTimeout(propiedades.tiempoTotal());

        RestClient clienteRenap = RestClient.builder()
                .baseUrl(propiedades.url())
                .requestFactory(fabrica)
                .build();
        RenapTokenProvider tokens = new RenapTokenProvider(propiedades, fabrica);
        return new RenapCliente(clienteRenap, tokens, propiedades.tiempoTotal());
    }

    @Bean
    public RenapCiudadanoAdapter renapCiudadanoAdapter(RenapCliente renap) {
        return new RenapCiudadanoAdapter(renap);
    }

    @Bean
    public RenapTerritorioAdapter renapTerritorioAdapter(
            RenapCliente renap,
            PropiedadesRenap propiedades) {

        return new RenapTerritorioAdapter(renap, propiedades.vigenciaCatalogos());
    }
}
