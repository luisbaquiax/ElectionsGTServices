package com.luisbaquiax.adminelectoralservice.modules.files.usecases.publicar.application;

import com.luisbaquiax.adminelectoralservice.modules.files.application.port.out.IArchivoRepository;
import com.luisbaquiax.adminelectoralservice.modules.files.domain.models.Archivo;
import com.luisbaquiax.adminelectoralservice.modules.files.domain.models.Visibilidad;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.BusinessRuleException;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PublicarArchivoUseCaseTest {

    @Mock
    private IArchivoRepository archivos;
    @InjectMocks
    private PublicarArchivoUseCase useCase;

    @Test
    void publicaUnaImagen() {
        when(archivos.buscarPorId(1)).thenReturn(Optional.of(
                archivo("image/png", Visibilidad.PRIVATE)));

        useCase.ejecutar(new PublicarArchivoCommand(1));

        verify(archivos).guardar(archivo("image/png", Visibilidad.PUBLIC));
    }

    @Test
    void noPublicaUnDocumento() {
        when(archivos.buscarPorId(1)).thenReturn(Optional.of(
                archivo("application/pdf", Visibilidad.PRIVATE)));

        assertThatThrownBy(() -> useCase.ejecutar(new PublicarArchivoCommand(1)))
                .isInstanceOf(BusinessRuleException.class)
                .extracting("code").isEqualTo("archivo-no-publicable");
        verify(archivos, never()).guardar(any());
    }

    @Test
    void rechazaUnArchivoInexistente() {
        when(archivos.buscarPorId(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.ejecutar(new PublicarArchivoCommand(1)))
                .isInstanceOf(NotFoundException.class)
                .extracting("code").isEqualTo("archivo-no-encontrado");
    }

    private static Archivo archivo(String tipo, Visibilidad visibilidad) {
        return new Archivo(
                1L, "bucket", "clave", "nombre", tipo, 10, visibilidad, 7, Instant.EPOCH);
    }
}
