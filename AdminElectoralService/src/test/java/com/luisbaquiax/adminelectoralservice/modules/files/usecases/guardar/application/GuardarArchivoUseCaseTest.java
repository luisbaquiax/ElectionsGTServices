package com.luisbaquiax.adminelectoralservice.modules.files.usecases.guardar.application;

import com.luisbaquiax.adminelectoralservice.modules.files.application.api.UsoArchivo;
import com.luisbaquiax.adminelectoralservice.modules.files.application.port.out.IArchivoRepository;
import com.luisbaquiax.adminelectoralservice.modules.files.application.port.out.IObjetoStorage;
import com.luisbaquiax.adminelectoralservice.modules.files.domain.models.Archivo;
import com.luisbaquiax.adminelectoralservice.modules.files.domain.models.Visibilidad;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ExternalServiceException;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GuardarArchivoUseCaseTest {

    private static final Instant AHORA = Instant.parse("2026-12-17T12:00:00Z");
    private static final int MAXIMO_IMAGEN = 2 * 1024 * 1024;
    private static final int MAXIMO_DOCUMENTO = 5 * 1024 * 1024;
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PDF = "%PDF-".getBytes(StandardCharsets.US_ASCII);

    @Mock
    private IObjetoStorage objetos;
    @Mock
    private IArchivoRepository archivos;

    private GuardarArchivoUseCase useCase;

    @BeforeEach
    void preparar() {
        useCase = new GuardarArchivoUseCase(
                new GuardarArchivoValidator(),
                objetos,
                archivos,
                Clock.fixed(AHORA, ZoneOffset.UTC));
    }

    @Test
    void guardaUnPrivadoConUnaClaveQueNoRevelaDatos() {
        Archivo guardado = guardar(UsoArchivo.IMAGEN, "2456789010901.png", PNG);

        assertThat(UUID.fromString(guardado.clave())).hasToString(guardado.clave());
        assertThat(guardado.bucket()).isEqualTo("bucket");
        assertThat(guardado.nombreOriginal()).isEqualTo("2456789010901.png");
        assertThat(guardado.tipoContenido()).isEqualTo("image/png");
        assertThat(guardado.bytes()).isEqualTo(PNG.length);
        assertThat(guardado.visibilidad()).isEqualTo(Visibilidad.PRIVATE);
        assertThat(guardado.usuarioId()).isEqualTo(7);
        assertThat(guardado.creadoEn()).isEqualTo(AHORA);
        verify(objetos).subir(guardado.clave(), "image/png", PNG);
    }

    @Test
    void aceptaUnaImagenDelTamanoMaximo() {
        assertThat(guardar(UsoArchivo.IMAGEN, "foto.jpg", rellenar(JPEG, MAXIMO_IMAGEN)).bytes())
                .isEqualTo(MAXIMO_IMAGEN);
    }

    @Test
    void aceptaUnDocumentoDelTamanoMaximo() {
        Archivo guardado =
                guardar(UsoArchivo.DOCUMENTO, "acta.pdf", rellenar(PDF, MAXIMO_DOCUMENTO));

        assertThat(guardado.bytes()).isEqualTo(MAXIMO_DOCUMENTO);
        assertThat(guardado.tipoContenido()).isEqualTo("application/pdf");
    }

    @Test
    void rechazaUnByteDeMas() {
        verificarRechazo(UsoArchivo.IMAGEN, rellenar(PNG, MAXIMO_IMAGEN + 1),
                "archivo-demasiado-grande");
        verificarRechazo(UsoArchivo.DOCUMENTO, rellenar(PDF, MAXIMO_DOCUMENTO + 1),
                "archivo-demasiado-grande");
    }

    @ParameterizedTest
    @EnumSource(UsoArchivo.class)
    void rechazaUnArchivoVacio(UsoArchivo uso) {
        verificarRechazo(uso, new byte[0], "archivo-vacio");
        verificarRechazo(uso, null, "archivo-vacio");
    }

    @Test
    void rechazaUnTipoFalsoAunqueLaExtensionSeaValida() {
        byte[] html = "<html></html>".getBytes(StandardCharsets.US_ASCII);

        verificarRechazo(UsoArchivo.IMAGEN, html, "archivo-tipo-invalido");
        verificarRechazo(UsoArchivo.DOCUMENTO, html, "archivo-tipo-invalido");
        verificarRechazo(UsoArchivo.IMAGEN, PDF, "archivo-tipo-invalido");
        verificarRechazo(UsoArchivo.DOCUMENTO, PNG, "archivo-tipo-invalido");
        verificarRechazo(UsoArchivo.IMAGEN, new byte[] {(byte) 0x89}, "archivo-tipo-invalido");
    }

    @ParameterizedTest
    @CsvSource(value = {
            "C:\\Users\\ana\\logo.png | logo.png",
            "../../etc/logo.png | logo.png",
            "carpeta/ | archivo",
            " | archivo"
    }, delimiter = '|')
    void normalizaElNombre(String original, String esperado) {
        assertThat(guardar(UsoArchivo.IMAGEN, original, PNG).nombreOriginal())
                .isEqualTo(esperado);
    }

    @Test
    void recortaUnNombreQueNoCabeEnLaColumna() {
        assertThat(guardar(UsoArchivo.IMAGEN, "a".repeat(300), PNG).nombreOriginal())
                .hasSize(255);
    }

    @Test
    void eliminaElObjetoSiFallaLaBase() {
        IllegalStateException fallo = new IllegalStateException("base caída");
        when(objetos.subir(anyString(), anyString(), any())).thenReturn("bucket");
        when(archivos.guardar(any())).thenThrow(fallo);

        assertThatThrownBy(() -> useCase.ejecutar(nuevo(UsoArchivo.IMAGEN, "logo.png", PNG)))
                .isSameAs(fallo);

        ArgumentCaptor<String> clave = ArgumentCaptor.forClass(String.class);
        verify(objetos).subir(clave.capture(), anyString(), any());
        verify(objetos).eliminar("bucket", clave.getValue());
    }

    @Test
    void conservaElErrorOriginalSiTambienFallaLaCompensacion() {
        IllegalStateException fallo = new IllegalStateException("base caída");
        ExternalServiceException caido = almacenamientoCaido();
        when(objetos.subir(anyString(), anyString(), any())).thenReturn("bucket");
        when(archivos.guardar(any())).thenThrow(fallo);
        doThrow(caido).when(objetos).eliminar(eq("bucket"), anyString());

        assertThatThrownBy(() -> useCase.ejecutar(nuevo(UsoArchivo.IMAGEN, "logo.png", PNG)))
                .isSameAs(fallo)
                .hasSuppressedException(caido);
    }

    @Test
    void noGuardaMetadatosSiFallaLaSubida() {
        when(objetos.subir(anyString(), anyString(), any())).thenThrow(almacenamientoCaido());

        assertThatThrownBy(() -> useCase.ejecutar(nuevo(UsoArchivo.IMAGEN, "logo.png", PNG)))
                .isInstanceOf(ExternalServiceException.class);
        verifyNoInteractions(archivos);
    }

    private Archivo guardar(UsoArchivo uso, String nombre, byte[] contenido) {
        when(objetos.subir(anyString(), anyString(), any())).thenReturn("bucket");
        when(archivos.guardar(any())).thenAnswer(llamada -> conId(llamada.getArgument(0)));

        assertThat(useCase.ejecutar(nuevo(uso, nombre, contenido))).isEqualTo(15);

        ArgumentCaptor<Archivo> guardado = ArgumentCaptor.forClass(Archivo.class);
        verify(archivos).guardar(guardado.capture());
        return guardado.getValue();
    }

    private void verificarRechazo(UsoArchivo uso, byte[] contenido, String codigo) {
        assertThatThrownBy(() -> useCase.ejecutar(nuevo(uso, "logo.png", contenido)))
                .isInstanceOf(ValidationException.class)
                .extracting("code").isEqualTo(codigo);
        verifyNoInteractions(objetos, archivos);
    }

    private static GuardarArchivoCommand nuevo(UsoArchivo uso, String nombre, byte[] contenido) {
        return new GuardarArchivoCommand(uso, nombre, contenido, 7);
    }

    private static Archivo conId(Archivo archivo) {
        return new Archivo(
                15L,
                archivo.bucket(),
                archivo.clave(),
                archivo.nombreOriginal(),
                archivo.tipoContenido(),
                archivo.bytes(),
                archivo.visibilidad(),
                archivo.usuarioId(),
                archivo.creadoEn());
    }

    private static byte[] rellenar(byte[] firma, int tamano) {
        return Arrays.copyOf(firma, tamano);
    }

    private static ExternalServiceException almacenamientoCaido() {
        return new ExternalServiceException(
                "almacenamiento-no-disponible", "No disponible", null, null);
    }
}
