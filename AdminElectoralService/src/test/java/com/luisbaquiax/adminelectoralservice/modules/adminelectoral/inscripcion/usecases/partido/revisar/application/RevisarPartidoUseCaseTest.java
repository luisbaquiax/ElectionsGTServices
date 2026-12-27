package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.revisar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events.RevisionResuelta;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Revision;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.helpers.DetallePartidos;
import org.junit.jupiter.api.Test;

import static com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class RevisarPartidoUseCaseTest {

    private final EscenarioSolicitudes e = new EscenarioSolicitudes();
    private final RevisarPartidoUseCase revisar = new RevisarPartidoUseCase(
            e.elecciones,
            e.partidos,
            e.archivos,
            e.registro,
            new DetallePartidos(e.elecciones, e.revisiones),
            e.reloj);

    @Test
    void aprobarPublicaElLogotipoYAvisa() {
        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.PENDIENTE));

        RevisarPartidoResult aprobado = revisar(EstadoSolicitud.APROBADO, " ", 3);

        assertThat(aprobado.estado()).isEqualTo(EstadoSolicitud.APROBADO);
        verify(e.almacenamiento).publicar(10);
        verify(e.outbox).registrar(
                RevisionResuelta.TIPO,
                5L,
                EscenarioSolicitudes.AHORA,
                new RevisionResuelta(
                        TipoTramite.PARTIDO,
                        5,
                        "Partido",
                        EscenarioSolicitudes.REPRESENTANTE.valor(),
                        EstadoSolicitud.APROBADO,
                        null,
                        EscenarioSolicitudes.AHORA));
    }

    @Test
    void observarGuardaElMotivoSinPublicarElLogotipo() {
        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.PENDIENTE));

        revisar(EstadoSolicitud.OBSERVADO, "Ilegible", 3);

        verify(e.almacenamiento, never()).publicar(anyLong());
        verify(e.revisiones).agregar(TipoTramite.PARTIDO, 5, new Revision(
                EstadoSolicitud.PENDIENTE,
                EstadoSolicitud.OBSERVADO,
                "Ilegible",
                2,
                EscenarioSolicitudes.AHORA));
    }

    @Test
    void rechazaRevisionesQueNoProceden() {
        fallaCon("motivo-obligatorio", () -> revisar(EstadoSolicitud.RECHAZADO, null, 3));
        fallaCon("partido-no-encontrado", () -> revisar(EstadoSolicitud.APROBADO, null, 3));

        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.PENDIENTE));
        fallaCon("modificacion-concurrente", () -> revisar(EstadoSolicitud.APROBADO, null, 2));
        e.eleccionEn(EstadoEleccion.PROGRAMADA);
        fallaCon("eleccion-estado-no-permitido",
                () -> revisar(EstadoSolicitud.APROBADO, null, 3));
        verify(e.partidos, never()).guardar(any());
        verifyNoInteractions(e.outbox);
    }

    private RevisarPartidoResult revisar(EstadoSolicitud estado, String motivo, long version) {
        return revisar.ejecutar(new RevisarPartidoCommand(
                5, estado, motivo, version, EscenarioSolicitudes.REVISOR));
    }
}
