package com.luisbaquiax.adminelectoralservice.modules.files.infrastructure.config;

import io.minio.MinioClient;
import okhttp3.OkHttpClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(PropiedadesArchivos.class)
public class ConfiguracionArchivos {

    /** Región por defecto de S3; fijarla evita que el cliente la consulte antes de operar. */
    private static final String REGION = "us-east-1";

    /** No se conecta al crearse: la aplicación arranca aunque el almacenamiento esté caído. */
    @Bean
    public MinioClient clienteMinio(PropiedadesArchivos propiedades) {
        OkHttpClient clienteHttp = new OkHttpClient.Builder()
                .connectTimeout(propiedades.tiempoConexion())
                .readTimeout(propiedades.tiempoTotal())
                .writeTimeout(propiedades.tiempoTotal())
                .callTimeout(propiedades.tiempoTotal())
                .build();
        return MinioClient.builder()
                .endpoint(propiedades.url())
                .region(REGION)
                .credentials(propiedades.usuario(), propiedades.contrasena())
                .httpClient(clienteHttp, true)
                .build();
    }
}
