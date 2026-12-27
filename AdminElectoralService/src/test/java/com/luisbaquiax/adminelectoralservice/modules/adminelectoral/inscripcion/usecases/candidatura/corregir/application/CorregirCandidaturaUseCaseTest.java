package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.corregir.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events.CandidaturaEnviada;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Candidatura;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.EscenarioCandidaturas;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.ArchivoSubido;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.EscenarioCandidaturas.CANDIDATO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CorregirCandidaturaUseCaseTest {

    private final EscenarioCandidaturas c = new EscenarioCandidaturas();
    private final EscenarioSolicitudes e = c.e;
    private final CorregirCandidaturaValidator validator = new CorregirCandidaturaValidator(
            c.plazo,
            c.noRepresentante,
            c.municipioConCentros,
            c.candidatoUnico,
            c.cargoDisponible);
    private final CorregirCandidaturaUseCase corregir = new CorregirCandidaturaUseCase(
            e.elecciones,
            e.partidos,
            c.candidaturas,
            c.municipioSegunCargo,
            validator,
            c.validadorCiudadano,
            e.archivos,
            new CorregirCandidaturaTransaccion(
                    e.elecciones,
                    c.candidaturas,
                    validator,
                    e.registro,
                    c.detalle,
                    e.reloj));

    @Test
    void corrigeTodosLosCamposYConservaLosArchivosQueNoSeEnvian() {
        c.existe(EstadoSolicitud.OBSERVADO);

        CorregirCandidaturaResult corregida = corregir.ejecutar(new CorregirCandidaturaCommand(
                9,
                4,
                CANDIDATO,
                Cargo.PRESIDENCIA,
                null,
                null,
                null,
                EscenarioSolicitudes.CIUDADANO));

        assertThat(corregida.estado()).isEqualTo(EstadoSolicitud.PENDIENTE);
        assertThat(corregida.cargo()).isEqualTo(Cargo.PRESIDENCIA);
        assertThat(corregida.municipio()).isNull();
        Candidatura guardada = guardada();
        assertThat(guardada.fotografiaId()).isEqualTo(30);
        assertThat(guardada.documentoId()).isEqualTo(40);
        verify(e.outbox).registrar(
                CandidaturaEnviada.TIPO,
                9L,
                EscenarioSolicitudes.AHORA,
                new CandidaturaEnviada(
                        9,
                        "Ana Lucía Pérez",
                        Cargo.PRESIDENCIA,
                        null,
                        EscenarioSolicitudes.REPRESENTANTE.valor(),
                        EstadoSolicitud.OBSERVADO,
                        EscenarioSolicitudes.AHORA));
        verifyNoInteractions(e.almacenamiento);
    }

    @Test
    void alCorregirNoChocaConsigoMismaYSustituyeLosArchivos() {
        Candidatura propia = c.existe(EstadoSolicitud.OBSERVADO);
        when(c.candidaturas.buscarActivaDe(1, CANDIDATO)).thenReturn(Optional.of(propia));
        when(c.candidaturas.buscarActivaEnCargo(5, Cargo.ALCALDIA, "0101"))
                .thenReturn(Optional.of(propia));

        corregir(4, EscenarioSolicitudes.CIUDADANO);

        Candidatura guardada = guardada();
        assertThat(guardada.fotografiaId()).isEqualTo(100);
        assertThat(guardada.documentoId()).isEqualTo(200);
        verify(e.almacenamiento).eliminar(30);
        verify(e.almacenamiento).eliminar(40);
    }

    @Test
    void rechazaCorreccionesQueNoProceden() {
        fallaCon("candidatura-no-encontrada",
                () -> corregir(4, EscenarioSolicitudes.CIUDADANO));
        c.existe(EstadoSolicitud.OBSERVADO);
        fallaCon("solicitud-ajena", () -> corregir(4, EscenarioSolicitudes.OTRO));
        fallaCon("modificacion-concurrente",
                () -> corregir(3, EscenarioSolicitudes.CIUDADANO));
        c.existe(EstadoSolicitud.PENDIENTE);
        fallaCon("solicitud-no-editable",
                () -> corregir(4, EscenarioSolicitudes.CIUDADANO));
    }

    private CorregirCandidaturaResult corregir(long version, Solicitante solicitante) {
        ArchivoSubido imagen = EscenarioSolicitudes.IMAGEN;
        return corregir.ejecutar(new CorregirCandidaturaCommand(
                9,
                version,
                CANDIDATO,
                Cargo.ALCALDIA,
                "0101",
                imagen,
                EscenarioSolicitudes.DOCUMENTO,
                solicitante));
    }

    private Candidatura guardada() {
        ArgumentCaptor<Candidatura> guardada = ArgumentCaptor.forClass(Candidatura.class);
        verify(c.candidaturas).guardar(guardada.capture());
        return guardada.getValue();
    }
}
