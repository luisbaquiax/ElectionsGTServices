package com.luisbaquiax.adminelectoralservice.modules.files.usecases.eliminar.application;

import com.luisbaquiax.adminelectoralservice.modules.files.application.port.out.IArchivoRepository;
import com.luisbaquiax.adminelectoralservice.modules.files.application.port.out.IObjetoStorage;
import com.luisbaquiax.adminelectoralservice.modules.files.domain.models.Archivo;
import com.luisbaquiax.adminelectoralservice.modules.files.domain.models.Visibilidad;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ExternalServiceException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EliminarArchivoUseCaseTest {

    @Mock
    private IArchivoRepository archivos;
    @Mock
    private IObjetoStorage objetos;
    @InjectMocks
    private EliminarArchivoUseCase useCase;

    @Test
    void eliminaLosMetadatosAntesQueElObjeto() {
        existe();

        useCase.ejecutar(new EliminarArchivoCommand(1));

        InOrder orden = inOrder(archivos, objetos);
        orden.verify(archivos).eliminar(1);
        orden.verify(objetos).eliminar("bucket", "clave");
    }

    @Test
    void noFallaSiElArchivoNoExiste() {
        when(archivos.buscarPorId(1)).thenReturn(Optional.empty());

        useCase.ejecutar(new EliminarArchivoCommand(1));

        verify(archivos, never()).eliminar(anyLong());
        verifyNoInteractions(objetos);
    }

    @Test
    void noFallaSiElAlmacenamientoEstaCaido() {
        existe();
        doThrow(new ExternalServiceException(
                "almacenamiento-no-disponible", "No disponible", null, null))
                .when(objetos).eliminar("bucket", "clave");

        assertThatCode(() -> useCase.ejecutar(new EliminarArchivoCommand(1)))
                .doesNotThrowAnyException();
        verify(archivos).eliminar(1);
    }

    private void existe() {
        when(archivos.buscarPorId(1)).thenReturn(Optional.of(new Archivo(
                1L, "bucket", "clave", "logo.png", "image/png", 3, Visibilidad.PRIVATE, 7,
                Instant.EPOCH)));
    }
}
