package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.descargarfotografia.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.EscenarioCandidaturas;
import com.luisbaquiax.adminelectoralservice.modules.files.application.api.ArchivoContenido;
import org.junit.jupiter.api.Test;

import static com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DescargarFotografiaUseCaseTest {

    private final EscenarioCandidaturas c = new EscenarioCandidaturas();
    private final DescargarFotografiaUseCase descargar =
            new DescargarFotografiaUseCase(c.candidaturas, c.e.partidos, c.e.archivos);

    @Test
    void elRepresentanteDescargaPeroOtroCiudadanoNo() {
        c.existe(EstadoSolicitud.PENDIENTE);
        when(c.e.almacenamiento.abrir(30))
                .thenReturn(new ArchivoContenido(30, "a.png", "image/png", new byte[]{1}));

        fallaCon("solicitud-ajena", () -> descargar.ejecutar(
                new DescargarFotografiaQuery(9, EscenarioSolicitudes.OTRO)));
        descargar.ejecutar(new DescargarFotografiaQuery(9, EscenarioSolicitudes.CIUDADANO));

        verify(c.e.almacenamiento).abrir(30);
        verify(c.e.almacenamiento, never()).abrir(40);
    }
}
