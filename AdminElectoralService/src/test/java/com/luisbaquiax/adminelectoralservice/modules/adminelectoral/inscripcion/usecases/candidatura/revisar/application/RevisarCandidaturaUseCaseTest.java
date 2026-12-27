package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.revisar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events.RevisionResuelta;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.EscenarioCandidaturas;
import org.junit.jupiter.api.Test;

import static com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class RevisarCandidaturaUseCaseTest {

    private final EscenarioCandidaturas c = new EscenarioCandidaturas();
    private final EscenarioSolicitudes e = c.e;
    private final RevisarCandidaturaUseCase revisar = new RevisarCandidaturaUseCase(
            e.elecciones,
            e.partidos,
            c.candidaturas,
            e.archivos,
            e.registro,
            c.detalle,
            e.reloj);

    @Test
    void aprobarPublicaLaFotografiaYAvisaAlRepresentante() {
        c.existe(EstadoSolicitud.PENDIENTE);

        revisar(EstadoSolicitud.APROBADO, null);

        verify(e.almacenamiento).publicar(30);
        verify(e.outbox).registrar(
                RevisionResuelta.TIPO,
                9L,
                EscenarioSolicitudes.AHORA,
                new RevisionResuelta(
                        TipoTramite.CANDIDATURA,
                        9,
                        "Ana",
                        EscenarioSolicitudes.REPRESENTANTE.valor(),
                        EstadoSolicitud.APROBADO,
                        null,
                        EscenarioSolicitudes.AHORA));
    }

    @Test
    void rechazarNoPublicaLaFotografiaYEsFinal() {
        c.existe(EstadoSolicitud.PENDIENTE);
        revisar(EstadoSolicitud.RECHAZADO, "Documento ajeno");
        verify(e.almacenamiento, never()).publicar(anyLong());

        c.existe(EstadoSolicitud.RECHAZADO);
        fallaCon("revision-no-permitida", () -> revisar(EstadoSolicitud.APROBADO, null));
    }

    private void revisar(EstadoSolicitud estado, String motivo) {
        revisar.ejecutar(new RevisarCandidaturaCommand(
                9, estado, motivo, 4, EscenarioSolicitudes.REVISOR));
    }
}
