package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.descargardocumento.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.EscenarioCandidaturas;
import com.luisbaquiax.adminelectoralservice.modules.files.application.api.ArchivoContenido;
import org.junit.jupiter.api.Test;

import static com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DescargarDocumentoCandidaturaUseCaseTest {

    private final EscenarioCandidaturas c = new EscenarioCandidaturas();
    private final DescargarDocumentoCandidaturaUseCase descargar =
            new DescargarDocumentoCandidaturaUseCase(c.candidaturas, c.e.partidos, c.e.archivos);

    @Test
    void elRepresentanteDescargaPeroOtroCiudadanoNo() {
        c.existe(EstadoSolicitud.PENDIENTE);
        when(c.e.almacenamiento.abrir(40))
                .thenReturn(new ArchivoContenido(40, "a.pdf", "application/pdf", new byte[]{1}));

        fallaCon("solicitud-ajena", () -> descargar.ejecutar(
                new DescargarDocumentoCandidaturaQuery(9, EscenarioSolicitudes.OTRO)));
        descargar.ejecutar(new DescargarDocumentoCandidaturaQuery(
                9,
                EscenarioSolicitudes.CIUDADANO));

        verify(c.e.almacenamiento).abrir(40);
        verify(c.e.almacenamiento, never()).abrir(30);
    }
}
