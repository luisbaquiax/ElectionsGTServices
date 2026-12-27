package com.luisbaquiax.adminelectoralservice.modules.files.infrastructure.storage;

import com.luisbaquiax.adminelectoralservice.modules.files.domain.exceptions.StorageUnavailableException;
import com.luisbaquiax.adminelectoralservice.modules.files.infrastructure.config.ConfiguracionArchivos;
import com.luisbaquiax.adminelectoralservice.modules.files.infrastructure.config.PropiedadesArchivos;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ExternalServiceTimeoutException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MinioObjetoStorageTest {

    private static final byte[] CONTENIDO = {1, 2, 3};

    @Test
    void informaUnAlmacenamientoCaido() throws IOException {
        int puertoCerrado;
        try (ServerSocket servidor = new ServerSocket(0)) {
            puertoCerrado = servidor.getLocalPort();
        }
        MinioObjetoStorage objetos = crear(puertoCerrado);

        assertThatThrownBy(() -> objetos.subir("clave", "image/png", CONTENIDO))
                .isExactlyInstanceOf(StorageUnavailableException.class)
                .extracting("code").isEqualTo("almacenamiento-no-disponible");
    }

    @Test
    void limitaElTiempoDeEspera() throws IOException {
        // Acepta la conexión, pero nunca responde.
        try (ServerSocket servidor =
                     new ServerSocket(0, 5, InetAddress.getLoopbackAddress())) {
            MinioObjetoStorage objetos = crear(servidor.getLocalPort());

            long inicio = System.nanoTime();
            assertThatThrownBy(() -> objetos.leer("bucket", "clave"))
                    .isInstanceOf(ExternalServiceTimeoutException.class)
                    .extracting("code").isEqualTo("almacenamiento-tiempo-agotado");
            assertThat(Duration.ofNanos(System.nanoTime() - inicio))
                    .isLessThan(Duration.ofSeconds(3));
        }
    }

    private static MinioObjetoStorage crear(int puerto) {
        PropiedadesArchivos propiedades = new PropiedadesArchivos(
                "http://127.0.0.1:" + puerto,
                "usuario",
                "contrasena",
                "bucket",
                Duration.ofMillis(500),
                Duration.ofMillis(500));
        return new MinioObjetoStorage(
                new ConfiguracionArchivos().clienteMinio(propiedades), propiedades);
    }
}
