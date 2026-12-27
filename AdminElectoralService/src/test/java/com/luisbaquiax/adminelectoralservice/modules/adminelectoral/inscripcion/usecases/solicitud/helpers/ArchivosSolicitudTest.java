package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers;

import com.luisbaquiax.adminelectoralservice.modules.files.application.api.IArchivoStorage;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ValidationException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ArchivosSolicitudTest {

    private static final ArchivoSubido IMAGEN = new ArchivoSubido("logo.png", new byte[]{1});
    private static final ArchivoSubido DOCUMENTO = new ArchivoSubido("acta.pdf", new byte[]{2});

    private final IArchivoStorage almacenamiento = mock(IArchivoStorage.class);
    private final ArchivosSolicitud archivos = new ArchivosSolicitud(almacenamiento);

    @Test
    void entregaLosIdsYConservaLosArchivosSiTodoSaleBien() {
        when(almacenamiento.guardar(any())).thenReturn(10L, 20L);

        String ids = archivos.subirYEjecutar(IMAGEN, DOCUMENTO, 7, (a, b) -> a + "-" + b);

        assertThat(ids).isEqualTo("10-20");
        verify(almacenamiento, never()).eliminar(anyLong());
    }

    @Test
    void siFallaLaSegundaSubidaEliminaLaPrimera() {
        ValidationException invalido = new ValidationException("archivo-tipo-invalido", "x");
        when(almacenamiento.guardar(any())).thenReturn(10L).thenThrow(invalido);

        assertThatThrownBy(() -> archivos.subirYEjecutar(IMAGEN, DOCUMENTO, 7, (a, b) -> a))
                .isSameAs(invalido);

        verify(almacenamiento).eliminar(10);
    }

    @Test
    void siFallaLaOperacionEliminaAmbosYConservaElErrorOriginal() {
        when(almacenamiento.guardar(any())).thenReturn(10L, 20L);
        doThrow(new IllegalStateException("limpieza")).when(almacenamiento).eliminar(10);

        assertThatThrownBy(() -> archivos.subirYEjecutar(IMAGEN, DOCUMENTO, 7, (a, b) -> {
            throw new IllegalStateException("original");
        })).hasMessage("original");

        verify(almacenamiento).eliminar(20);
    }

    @Test
    void soloEliminaUnArchivoSustituido() {
        archivos.eliminarSiCambio(10, 10);
        archivos.eliminarSiCambio(20, 30);

        verify(almacenamiento, never()).eliminar(10);
        verify(almacenamiento).eliminar(20);
    }
}
