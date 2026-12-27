package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.descargarlogotipo.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.adminelectoralservice.modules.files.application.api.ArchivoContenido;
import org.junit.jupiter.api.Test;

import static com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DescargarLogotipoUseCaseTest {

    private final EscenarioSolicitudes e = new EscenarioSolicitudes();
    private final DescargarLogotipoUseCase descargar =
            new DescargarLogotipoUseCase(e.partidos, e.archivos);

    @Test
    void elPersonalDescargaPeroOtroCiudadanoNo() {
        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.PENDIENTE));
        byte[] contenido = {1};
        when(e.almacenamiento.abrir(10))
                .thenReturn(new ArchivoContenido(10, "a.png", "image/png", contenido));

        DescargarLogotipoResult archivo = descargar.ejecutar(
                new DescargarLogotipoQuery(5, EscenarioSolicitudes.REVISOR));

        assertThat(archivo.nombreOriginal()).isEqualTo("a.png");
        assertThat(archivo.contenido()).isEqualTo(contenido);
        fallaCon("solicitud-ajena", () -> descargar.ejecutar(
                new DescargarLogotipoQuery(5, EscenarioSolicitudes.OTRO)));
        verify(e.almacenamiento, never()).abrir(20);
    }
}
