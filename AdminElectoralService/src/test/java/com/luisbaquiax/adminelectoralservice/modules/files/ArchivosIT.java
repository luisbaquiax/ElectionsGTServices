package com.luisbaquiax.adminelectoralservice.modules.files;

import com.luisbaquiax.adminelectoralservice.TokensPrueba;
import com.luisbaquiax.adminelectoralservice.TestcontainersConfiguration;
import com.luisbaquiax.adminelectoralservice.modules.files.application.api.ArchivoContenido;
import com.luisbaquiax.adminelectoralservice.modules.files.application.api.IArchivoStorage;
import com.luisbaquiax.adminelectoralservice.modules.files.application.api.NuevoArchivo;
import com.luisbaquiax.adminelectoralservice.modules.files.application.api.UsoArchivo;
import com.luisbaquiax.adminelectoralservice.modules.files.domain.exceptions.StorageUnavailableException;
import com.luisbaquiax.adminelectoralservice.modules.files.infrastructure.config.ConfiguracionArchivos;
import com.luisbaquiax.adminelectoralservice.modules.files.infrastructure.config.PropiedadesArchivos;
import com.luisbaquiax.adminelectoralservice.modules.files.infrastructure.storage.MinioObjetoStorage;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.NotFoundException;
import io.minio.ListObjectsArgs;
import io.minio.MinioClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.MediaType.APPLICATION_PROBLEM_JSON;
import static org.springframework.http.MediaType.IMAGE_PNG;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Recorre el módulo con PostgreSQL y un almacenamiento S3 reales. El bucket no existe antes. */
@Testcontainers
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class ArchivosIT {

    private static final String USUARIO = "usuario-it";
    private static final String CONTRASENA = "contrasena-it";
    private static final byte[] PNG =
            {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 1, 2, 3};
    private static final byte[] PDF = "%PDF-1.7 ficticio".getBytes(StandardCharsets.US_ASCII);

    @Container
    static final GenericContainer<?> MINIO = new GenericContainer<>(
            DockerImageName.parse("pgsty/minio:RELEASE.2026-08-04T00-00-00Z"))
            .withCommand("server", "/data")
            .withEnv("MINIO_ROOT_USER", USUARIO)
            .withEnv("MINIO_ROOT_PASSWORD", CONTRASENA)
            .withExposedPorts(9000)
            .waitingFor(Wait.forHttp("/minio/health/ready").forPort(9000));

    @Autowired
    private IArchivoStorage archivos;
    @Autowired
    private PropiedadesArchivos propiedades;
    @Autowired
    private MinioClient minio;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private TransactionTemplate transaccion;
    @Autowired
    private MockMvc mockMvc;
    @LocalServerPort
    private int puerto;

    @DynamicPropertySource
    static void almacenamiento(DynamicPropertyRegistry registro) {
        registro.add("app.archivos.url", ArchivosIT::url);
        registro.add("app.archivos.usuario", () -> USUARIO);
        registro.add("app.archivos.contrasena", () -> CONTRASENA);
    }

    @Test
    void subeYDescargaUnDocumentoPrivado() {
        long id = archivos.guardar(new NuevoArchivo(UsoArchivo.DOCUMENTO, "acta.pdf", PDF, 1));

        ArchivoContenido abierto = archivos.abrir(id);

        assertThat(abierto.contenido()).isEqualTo(PDF);
        assertThat(abierto.tipoContenido()).isEqualTo("application/pdf");
        assertThat(abierto.nombreOriginal()).isEqualTo("acta.pdf");
        assertThat(existeObjeto(clave(id))).isTrue();
    }

    @Test
    void entregaUnaImagenSoloDespuesDePublicarla() throws Exception {
        long id = guardarImagen();
        verificarNoEncontrado(id);

        archivos.publicar(id);
        archivos.publicar(id);

        descargar(id)
                .andExpect(status().isOk())
                .andExpect(content().contentType(IMAGE_PNG))
                .andExpect(content().bytes(PNG))
                .andExpect(header().stringValues("X-Content-Type-Options", "nosniff"));
    }

    @Test
    void unArchivoInexistenteRespondeIgualQueUnoPrivado() throws Exception {
        verificarNoEncontrado(999_999);
    }

    @Test
    void rechazaUnIdQueNoEsNumerico() throws Exception {
        mockMvc.perform(get("/api/v1/archivos/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("solicitud-invalida"));
    }

    @Test
    void eliminaLosMetadatosYElObjeto() {
        long id = guardarImagen();
        String clave = clave(id);

        archivos.eliminar(id);
        archivos.eliminar(id);

        assertThatThrownBy(() -> archivos.abrir(id)).isInstanceOf(NotFoundException.class);
        assertThat(existeObjeto(clave)).isFalse();
    }

    @Test
    void publicarSeRevierteConLaTransaccionDeQuienLlama() throws Exception {
        long id = guardarImagen();

        transaccion.executeWithoutResult(estado -> {
            archivos.publicar(id);
            estado.setRollbackOnly();
        });

        verificarNoEncontrado(id);
    }

    @Test
    void noLlamaAlAlmacenamientoDentroDeUnaTransaccion() {
        assertThatThrownBy(() -> transaccion.execute(estado -> guardarImagen()))
                .isInstanceOf(IllegalTransactionStateException.class);
    }

    @Test
    void informaCredencialesInvalidas() {
        PropiedadesArchivos invalidas = new PropiedadesArchivos(
                url(),
                USUARIO,
                "contrasena-incorrecta",
                propiedades.bucket(),
                Duration.ofSeconds(2),
                Duration.ofSeconds(5));
        MinioObjetoStorage objetos = new MinioObjetoStorage(
                new ConfiguracionArchivos().clienteMinio(invalidas), invalidas);

        assertThatThrownBy(() -> objetos.subir("clave", "image/png", PNG))
                .isExactlyInstanceOf(StorageUnavailableException.class)
                .extracting("code").isEqualTo("almacenamiento-no-disponible");
    }

    /** Usa el servidor real, porque MockMvc no aplica los límites multipart. */
    @ParameterizedTest
    @ValueSource(ints = {5 * 1024 * 1024 + 1, 12 * 1024 * 1024})
    void respondeProblemDetailSiSpringCortaLaPeticion(int bytes) throws Exception {
        HttpRequest solicitud = HttpRequest.newBuilder(
                        URI.create("http://localhost:" + puerto + "/api/v1/elecciones"))
                .header("Authorization", "Bearer " + TokensPrueba.administrador())
                .header("Content-Type", "multipart/form-data; boundary=limite")
                .POST(HttpRequest.BodyPublishers.ofByteArray(multipart(bytes)))
                .build();

        HttpResponse<String> respuesta;
        try (HttpClient cliente = HttpClient.newHttpClient()) {
            respuesta = cliente.send(solicitud, HttpResponse.BodyHandlers.ofString());
        }

        assertThat(respuesta.statusCode()).isEqualTo(413);
        assertThat(respuesta.headers().firstValue("Content-Type"))
                .contains(APPLICATION_PROBLEM_JSON.toString());
        assertThat(respuesta.body()).contains("\"codigo\":\"contenido-demasiado-grande\"");
    }

    private static byte[] multipart(int bytes) {
        ByteArrayOutputStream cuerpo = new ByteArrayOutputStream();
        cuerpo.writeBytes(("--limite\r\nContent-Disposition: form-data; name=\"archivo\"; "
                + "filename=\"a.pdf\"\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
        cuerpo.writeBytes(new byte[bytes]);
        cuerpo.writeBytes("\r\n--limite--\r\n".getBytes(StandardCharsets.US_ASCII));
        return cuerpo.toByteArray();
    }

    private long guardarImagen() {
        return archivos.guardar(new NuevoArchivo(UsoArchivo.IMAGEN, "logo.png", PNG, 1));
    }

    private ResultActions descargar(long id) throws Exception {
        return mockMvc.perform(get("/api/v1/archivos/{id}", id));
    }

    private void verificarNoEncontrado(long id) throws Exception {
        descargar(id)
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.codigo").value("archivo-no-encontrado"))
                .andExpect(jsonPath("$.detail").value("El archivo no existe."));
    }

    private String clave(long id) {
        return jdbcTemplate.queryForObject(
                "select object_key from files.stored_file where id = ?", String.class, id);
    }

    private boolean existeObjeto(String clave) {
        return minio.listObjects(ListObjectsArgs.builder()
                        .bucket(propiedades.bucket())
                        .prefix(clave)
                        .build())
                .iterator()
                .hasNext();
    }

    private static String url() {
        return "http://" + MINIO.getHost() + ":" + MINIO.getMappedPort(9000);
    }
}
