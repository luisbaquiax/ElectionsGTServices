package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.inscribir.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events.PartidoEnviado;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Revision;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.validators.ReglaNombrePartidoUnico;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.validators.ReglaPlazoPartidos;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.validators.ReglaRepresentanteUnico;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class InscribirPartidoUseCaseTest {

    private final EscenarioSolicitudes e = new EscenarioSolicitudes();
    private final InscribirPartidoValidator validator = new InscribirPartidoValidator(
            new ReglaPlazoPartidos(e.reloj),
            new ReglaRepresentanteUnico(e.partidos),
            new ReglaNombrePartidoUnico(e.partidos));
    private final InscribirPartidoUseCase useCase = new InscribirPartidoUseCase(
            e.elecciones,
            validator,
            e.archivos,
            new InscribirPartidoTransaccion(
                    e.elecciones, e.partidos, validator, e.registro, e.reloj));

    @Test
    void inscribeAlCiudadanoComoRepresentante() {
        InscribirPartidoResult result = inscribir("E-1");

        assertThat(result.id()).isEqualTo(5);
        assertThat(result.eleccion()).isEqualTo("E-1");
        assertThat(result.nombre()).isEqualTo("Nuevo");
        assertThat(result.siglas()).isEqualTo("NVO");
        assertThat(result.representante())
                .isEqualTo(EscenarioSolicitudes.REPRESENTANTE.valor());
        assertThat(result.estado()).isEqualTo(EstadoSolicitud.PENDIENTE);
        assertThat(result.historial()).containsExactly(new InscribirPartidoResult.Historial(
                null, EstadoSolicitud.PENDIENTE, null, 7, EscenarioSolicitudes.AHORA));
        verify(e.partidos).guardar(new Partido(
                null,
                1,
                "Nuevo",
                "NVO",
                "55500002",
                EscenarioSolicitudes.REPRESENTANTE,
                100,
                200,
                EstadoSolicitud.PENDIENTE,
                0,
                EscenarioSolicitudes.AHORA,
                EscenarioSolicitudes.AHORA));
        verify(e.revisiones).agregar(TipoTramite.PARTIDO, 5, new Revision(
                null, EstadoSolicitud.PENDIENTE, null, 7, EscenarioSolicitudes.AHORA));
        verify(e.outbox).registrar(
                PartidoEnviado.TIPO,
                5L,
                EscenarioSolicitudes.AHORA,
                new PartidoEnviado(
                        5,
                        "Nuevo",
                        "NVO",
                        EscenarioSolicitudes.REPRESENTANTE.valor(),
                        null,
                        EscenarioSolicitudes.AHORA));
    }

    @Test
    void noSubeArchivosSiLaSolicitudNoProcede() {
        fallaCon("eleccion-no-encontrada", () -> inscribir("X"));

        existeOtro("Distinto", "NVO");
        fallaCon("partido-siglas-repetidas", () -> inscribir("E-1"));
        existeOtro("NUEVO", "OTR");
        fallaCon("partido-nombre-repetido", () -> inscribir("E-1"));
        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.PENDIENTE));
        fallaCon("representante-con-partido", () -> inscribir("E-1"));

        verifyNoInteractions(e.almacenamiento);
    }

    @Test
    void fueraDeConfiguracionNoSubeArchivos() {
        e.eleccionEn(EstadoEleccion.PROGRAMADA);

        fallaCon("eleccion-estado-no-permitido", () -> inscribir("E-1"));

        verifyNoInteractions(e.almacenamiento);
    }

    @Test
    void siLaEleccionCambiaDuranteLaSubidaEliminaLosArchivos() {
        e.bloqueadaEn(EstadoEleccion.PROGRAMADA);

        fallaCon("eleccion-estado-no-permitido", () -> inscribir("E-1"));

        verify(e.almacenamiento).eliminar(100);
        verify(e.almacenamiento).eliminar(200);
        verify(e.partidos, never()).guardar(any());
    }

    private InscribirPartidoResult inscribir(String eleccion) {
        return useCase.ejecutar(new InscribirPartidoCommand(
                eleccion,
                " Nuevo ",
                " NVO ",
                "55500002",
                EscenarioSolicitudes.IMAGEN,
                EscenarioSolicitudes.DOCUMENTO,
                EscenarioSolicitudes.CIUDADANO));
    }

    private void existeOtro(String nombre, String siglas) {
        when(e.partidos.buscarActivosConNombreOSiglas(1, "Nuevo", "NVO"))
                .thenReturn(List.of(new Partido(
                        6L,
                        1,
                        nombre,
                        siglas,
                        "55500009",
                        new Cui("1000000000909"),
                        1,
                        2,
                        EstadoSolicitud.PENDIENTE,
                        0,
                        EscenarioSolicitudes.AHORA,
                        EscenarioSolicitudes.AHORA)));
    }
}
