package com.luisbaquiax.adminelectoralservice.modules.files.usecases.abrir.application;

import com.luisbaquiax.adminelectoralservice.modules.files.application.api.ArchivoContenido;
import com.luisbaquiax.adminelectoralservice.modules.files.application.port.out.IArchivoRepository;
import com.luisbaquiax.adminelectoralservice.modules.files.application.port.out.IObjetoStorage;
import com.luisbaquiax.adminelectoralservice.modules.files.domain.models.Archivo;
import com.luisbaquiax.adminelectoralservice.modules.files.domain.models.Visibilidad;
import com.luisbaquiax.adminelectoralservice.modules.files.usecases.helpers.LectorArchivos;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AbrirArchivoUseCaseTest {

    private static final byte[] CONTENIDO = {1, 2, 3};

    @Mock
    private IArchivoRepository archivos;
    @Mock
    private IObjetoStorage objetos;

    private AbrirArchivoUseCase useCase;

    @BeforeEach
    void preparar() {
        useCase = new AbrirArchivoUseCase(archivos, new LectorArchivos(objetos));
    }

    @Test
    void abreUnArchivoPrivado() {
        existe(Visibilidad.PRIVATE);
        when(objetos.leer("bucket", "clave")).thenReturn(CONTENIDO);

        ArchivoContenido abierto = useCase.ejecutar(new AbrirArchivoQuery(1));

        assertThat(abierto.id()).isEqualTo(1);
        assertThat(abierto.nombreOriginal()).isEqualTo("logo.png");
        assertThat(abierto.tipoContenido()).isEqualTo("image/png");
        assertThat(abierto.contenido()).isEqualTo(CONTENIDO);
    }

    @Test
    void informaUnArchivoInexistente() {
        when(archivos.buscarPorId(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.ejecutar(new AbrirArchivoQuery(1)))
                .isInstanceOf(NotFoundException.class)
                .extracting("code").isEqualTo("archivo-no-encontrado");
        verifyNoInteractions(objetos);
    }

    private void existe(Visibilidad visibilidad) {
        when(archivos.buscarPorId(1)).thenReturn(Optional.of(new Archivo(
                1L, "bucket", "clave", "logo.png", "image/png", 3, visibilidad, 7,
                Instant.EPOCH)));
    }
}
