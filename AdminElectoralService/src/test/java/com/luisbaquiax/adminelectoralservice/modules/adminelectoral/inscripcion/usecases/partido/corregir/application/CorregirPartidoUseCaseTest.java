package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.corregir.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events.PartidoEnviado;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Revision;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.validators.ReglaNombrePartidoUnico;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.validators.ReglaPlazoPartidos;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.validators.ReglaRepresentanteUnico;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.ArchivoSubido;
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

class CorregirPartidoUseCaseTest {

    private final EscenarioSolicitudes e = new EscenarioSolicitudes();
    private final CorregirPartidoValidator validator = new CorregirPartidoValidator(
            new ReglaPlazoPartidos(e.reloj),
            new ReglaRepresentanteUnico(e.partidos),
            new ReglaNombrePartidoUnico(e.partidos));
    private final CorregirPartidoUseCase useCase = new CorregirPartidoUseCase(
            e.elecciones,
            e.partidos,
            validator,
            e.archivos,
            new CorregirPartidoTransaccion(
                    e.elecciones, e.partidos, e.revisiones, validator, e.registro, e.reloj));

    @Test
    void corrigeConservandoLosArchivosQueNoSeEnvian() {
        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.OBSERVADO));

        CorregirPartidoResult result = corregir(
                5, 3, "Nuevo", EscenarioSolicitudes.IMAGEN, null,
                EscenarioSolicitudes.CIUDADANO);

        assertThat(result.estado()).isEqualTo(EstadoSolicitud.PENDIENTE);
        assertThat(result.nombre()).isEqualTo("Nuevo");
        assertThat(result.eleccion()).isEqualTo("E-1");
        verify(e.partidos).guardar(guardado(100, 20));
        verify(e.almacenamiento).eliminar(10);
        verify(e.almacenamiento, never()).eliminar(20);
        verify(e.revisiones).agregar(TipoTramite.PARTIDO, 5, new Revision(
                EstadoSolicitud.OBSERVADO,
                EstadoSolicitud.PENDIENTE,
                null,
                7,
                EscenarioSolicitudes.AHORA));
        verify(e.outbox).registrar(
                PartidoEnviado.TIPO,
                5L,
                EscenarioSolicitudes.AHORA,
                new PartidoEnviado(
                        5,
                        "Nuevo",
                        "NVO",
                        EscenarioSolicitudes.REPRESENTANTE.valor(),
                        EstadoSolicitud.OBSERVADO,
                        EscenarioSolicitudes.AHORA));
    }

    @Test
    void corrigeConservandoElLogotipo() {
        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.OBSERVADO));

        corregir(5, 3, "Nuevo", null, EscenarioSolicitudes.DOCUMENTO,
                EscenarioSolicitudes.CIUDADANO);

        verify(e.partidos).guardar(guardado(10, 100));
        verify(e.almacenamiento).eliminar(20);
        verify(e.almacenamiento, never()).eliminar(10);
    }

    @Test
    void rechazaCorreccionesQueNoProceden() {
        fallaCon("partido-no-encontrado",
                () -> corregir(9, 3, EscenarioSolicitudes.CIUDADANO));

        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.OBSERVADO));
        fallaCon("solicitud-ajena", () -> corregir(5, 3, EscenarioSolicitudes.OTRO));
        fallaCon("modificacion-concurrente",
                () -> corregir(5, 2, EscenarioSolicitudes.CIUDADANO));
        existeOtroConNombre("nuevo");
        fallaCon("partido-nombre-repetido",
                () -> corregir(5, 3, EscenarioSolicitudes.CIUDADANO));
        e.existe(EscenarioSolicitudes.partido(EstadoSolicitud.APROBADO));
        fallaCon("solicitud-no-editable",
                () -> corregir(5, 3, EscenarioSolicitudes.CIUDADANO));

        verifyNoInteractions(e.almacenamiento);
        verify(e.partidos, never()).guardar(any());
    }

    private CorregirPartidoResult corregir(long id, long version, Solicitante solicitante) {
        return corregir(id, version, "Nuevo", EscenarioSolicitudes.IMAGEN,
                EscenarioSolicitudes.DOCUMENTO, solicitante);
    }

    private CorregirPartidoResult corregir(
            long id,
            long version,
            String nombre,
            ArchivoSubido logotipo,
            ArchivoSubido documentacion,
            Solicitante solicitante) {
        return useCase.ejecutar(new CorregirPartidoCommand(
                id, version, nombre, " NVO ", "55500002", logotipo, documentacion, solicitante));
    }

    /** El partido 5 del escenario, corregido con esos archivos. */
    private static Partido guardado(long logotipoId, long documentacionId) {
        return new Partido(
                5L,
                1,
                "Nuevo",
                "NVO",
                "55500002",
                EscenarioSolicitudes.REPRESENTANTE,
                logotipoId,
                documentacionId,
                EstadoSolicitud.PENDIENTE,
                3,
                EscenarioSolicitudes.AHORA,
                EscenarioSolicitudes.AHORA);
    }

    private void existeOtroConNombre(String nombre) {
        when(e.partidos.buscarActivosConNombreOSiglas(1, "Nuevo", "NVO"))
                .thenReturn(List.of(new Partido(
                        6L,
                        1,
                        nombre,
                        "OTR",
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
