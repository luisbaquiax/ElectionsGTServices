package com.luisbaquiax.adminelectoralservice.modules.renap.infrastructure.http;

import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.DepartamentoResumen;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.MunicipioResumen;
import com.luisbaquiax.adminelectoralservice.modules.renap.infrastructure.config.ConfiguracionRenap;
import com.luisbaquiax.adminelectoralservice.modules.renap.infrastructure.config.PropiedadesRenap;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ExternalServiceException;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ExternalServiceTimeoutException;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.NotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ValidationException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

/** Ejercita los catálogos contra un servidor HTTP local que imita el contrato de RENAP. */
class RenapTerritorioAdapterTest {

    private static final String DEPARTAMENTOS = """
            [{"code":"01","name":"Guatemala"},{"code":"09","name":"Quetzaltenango"}]
            """;
    private static final String MUNICIPIOS = """
            [{"code":"0101","name":"Guatemala","departmentCode":"01"},
            {"code":"0901","name":"Quetzaltenango","departmentCode":"09"},
            {"code":"0902","name":"Salcajá","departmentCode":"09"}]
            """;

    private final AtomicInteger consultas = new AtomicInteger();
    private final ExecutorService hilos = Executors.newVirtualThreadPerTaskExecutor();

    private HttpServer servidor;
    private RenapTerritorioAdapter adaptador;

    private volatile int estado = 200;
    private volatile String municipios = MUNICIPIOS;
    private volatile long demora;
    private volatile String ruta;
    private volatile String solicitudToken;

    @BeforeEach
    void iniciar() throws IOException {
        servidor = HttpServer.create(
                new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        servidor.setExecutor(hilos);
        servidor.createContext("/oauth2/token", this::responderToken);
        servidor.createContext("/v1/departments", peticion -> catalogo(peticion, DEPARTAMENTOS));
        servidor.createContext("/v1/municipalities", peticion -> catalogo(peticion, municipios));
        servidor.start();
        adaptador = crearAdaptador(Duration.ofHours(1));
    }

    @AfterEach
    void detener() {
        servidor.stop(0);
        hilos.shutdownNow();
    }

    @Test
    void listaLosDepartamentosConservandoLosCerosIniciales() {
        assertThat(adaptador.listarDepartamentos()).containsExactly(
                new DepartamentoResumen("01", "Guatemala"),
                new DepartamentoResumen("09", "Quetzaltenango"));

        assertThat(solicitudToken).contains("citizens:read").contains("territories:read");
    }

    @Test
    void listaSoloLosMunicipiosDelDepartamento() {
        assertThat(adaptador.listarMunicipios("09")).containsExactly(
                new MunicipioResumen("0901", "Quetzaltenango", "09"),
                new MunicipioResumen("0902", "Salcajá", "09"));

        assertThat(ruta).isEqualTo("/v1/municipalities");
    }

    @Test
    void buscaUnMunicipioPorCodigo() {
        assertThat(adaptador.buscarMunicipio("0902"))
                .contains(new MunicipioResumen("0902", "Salcajá", "09"));
        assertThat(adaptador.buscarMunicipio("0999")).isEmpty();
        assertThat(adaptador.buscarMunicipio("9901")).isEmpty();
    }

    @Test
    void losCodigosInexistentesNoGastanLaCuotaDeRenap() {
        for (String codigo : new String[] {"97", "98", "99"})
            assertThatThrownBy(() -> adaptador.listarMunicipios(codigo))
                    .isInstanceOf(NotFoundException.class)
                    .extracting("code").isEqualTo("departamento-no-encontrado");

        assertThat(consultas).hasValue(1);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "9", "0a", "090", "09011"})
    void rechazaCodigosMalFormadosSinLlamarARenap(String codigo) {
        assertThatThrownBy(() -> adaptador.listarMunicipios(codigo))
                .isInstanceOf(ValidationException.class)
                .extracting("code").isEqualTo("codigo-territorial-invalido");
        assertThatThrownBy(() -> adaptador.buscarMunicipio(codigo))
                .isInstanceOf(ValidationException.class);

        assertThat(consultas).hasValue(0);
    }

    @Test
    void laSegundaConsultaNoLlamaARenap() {
        adaptador.listarDepartamentos();
        adaptador.listarDepartamentos();
        assertThat(consultas).hasValue(1);

        adaptador.listarMunicipios("01");
        adaptador.listarMunicipios("09");
        adaptador.buscarMunicipio("0101");
        assertThat(consultas).hasValue(2);
    }

    @Test
    void vuelveAConsultarCuandoVenceLaVigencia() throws InterruptedException {
        adaptador = crearAdaptador(Duration.ofMillis(50));
        adaptador.listarDepartamentos();
        Thread.sleep(100);
        adaptador.listarDepartamentos();

        assertThat(consultas).hasValue(2);
    }

    @Test
    void reintentaDespuesDeUnErrorPorqueNoLoGuarda() {
        estado = 503;
        ExternalServiceException error = catchThrowableOfType(
                ExternalServiceException.class,
                () -> adaptador.listarMunicipios("09"));
        assertThat(error.getCode()).isEqualTo("renap-no-disponible");
        assertThat(error.getRetryAfter()).contains(Duration.ofSeconds(7));

        estado = 200;
        assertThat(adaptador.listarMunicipios("09")).hasSize(2);
    }

    @Test
    void unaRuta404DeRenapNoSeConfundeConUnDepartamentoInexistente() {
        estado = 404;

        assertThatThrownBy(() -> adaptador.listarMunicipios("09"))
                .isInstanceOf(ExternalServiceException.class)
                .extracting("code").isEqualTo("renap-no-disponible");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "[]",
            "[null]",
            "[{\"code\":\"0901\",\"departmentCode\":\"09\"}]",
            "[{\"code\":\"901\",\"name\":\"Quetzaltenango\",\"departmentCode\":\"09\"}]",
            "[{\"code\":\"0901\",\"name\":\"Quetzaltenango\",\"departmentCode\":\"01\"}]"
    })
    void rechazaUnCatalogoIncompletoYNoLoGuarda(String respuesta) {
        municipios = respuesta;
        assertThatThrownBy(() -> adaptador.listarMunicipios("09"))
                .isInstanceOf(ExternalServiceException.class)
                .extracting("code").isEqualTo("renap-respuesta-invalida");

        municipios = MUNICIPIOS;
        assertThat(adaptador.listarMunicipios("09")).hasSize(2);
    }

    @Test
    void limitaElTiempoDeEspera() {
        demora = 3000;

        long inicio = System.nanoTime();
        assertThatThrownBy(() -> adaptador.listarDepartamentos())
                .isInstanceOf(ExternalServiceTimeoutException.class)
                .extracting("code").isEqualTo("renap-tiempo-agotado");

        assertThat(Duration.ofNanos(System.nanoTime() - inicio))
                .isLessThan(Duration.ofMillis(2500));
    }

    private RenapTerritorioAdapter crearAdaptador(Duration vigencia) {
        String url = "http://" + servidor.getAddress().getHostString()
                + ":" + servidor.getAddress().getPort();
        PropiedadesRenap propiedades = new PropiedadesRenap(
                url,
                "cliente",
                "secreto",
                Duration.ofSeconds(1),
                Duration.ofMillis(1500),
                vigencia);
        ConfiguracionRenap configuracion = new ConfiguracionRenap();
        return configuracion.renapTerritorioAdapter(
                configuracion.renapCliente(propiedades), propiedades);
    }

    private void responderToken(HttpExchange intercambio) throws IOException {
        solicitudToken = URLDecoder.decode(
                new String(intercambio.getRequestBody().readAllBytes(), StandardCharsets.UTF_8),
                StandardCharsets.UTF_8);
        responder(intercambio, 200,
                "{\"access_token\":\"token\",\"token_type\":\"Bearer\",\"expires_in\":900}");
    }

    private void catalogo(HttpExchange intercambio, String cuerpo) throws IOException {
        consultas.incrementAndGet();
        ruta = intercambio.getRequestURI().toString();
        esperar(demora);
        if (estado == 503)
            intercambio.getResponseHeaders().set("Retry-After", "7");
        responder(intercambio, estado, estado == 200 ? cuerpo : "{\"status\":" + estado + "}");
    }

    private static void responder(
            HttpExchange intercambio,
            int estado,
            String cuerpo) throws IOException {

        byte[] bytes = cuerpo.getBytes(StandardCharsets.UTF_8);
        intercambio.getResponseHeaders().set("Content-Type", "application/json");
        intercambio.sendResponseHeaders(estado, bytes.length);
        intercambio.getResponseBody().write(bytes);
        intercambio.close();
    }

    private static void esperar(long milisegundos) {
        try {
            Thread.sleep(milisegundos);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
