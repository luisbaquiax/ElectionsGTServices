package com.luisbaquiax.votingservice.modules.voting.usecases.escrutar.application;

import com.luisbaquiax.votingservice.modules.voting.application.port.out.IResultadoRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.models.CandidaturaReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Cargo;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Conteo;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EleccionReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EmpadronadosMunicipio;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoEleccion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Nivel;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Publicacion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.VotosMunicipio;
import com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.MockitoAnnotations;

import java.time.Clock;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.CIERRE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class EscrutarEleccionUseCaseTest {

    private final EscenarioVotacion escenario = new EscenarioVotacion();
    private final IResultadoRepository resultados = mock(IResultadoRepository.class);
    @Captor
    private ArgumentCaptor<List<Conteo>> guardados;

    @BeforeEach
    void sembrar() {
        MockitoAnnotations.openMocks(this);
        when(escenario.padron.contarPorMunicipio(1)).thenReturn(List.of(
                new EmpadronadosMunicipio("01", "0101", 3),
                new EmpadronadosMunicipio("01", "0102", 2),
                new EmpadronadosMunicipio("09", "0901", 1)));
        when(escenario.candidaturas.listarAprobadas(1)).thenReturn(List.of(
                candidatura(10, Cargo.PRESIDENCIA, null),
                candidatura(20, Cargo.ALCALDIA, "0101")));
    }

    @Test
    void sumaLaPresidenciaEnTresNivelesYLaAlcaldiaSoloEnSuMunicipio() {
        List<Conteo> conteos = escrutar(List.of(
                new VotosMunicipio(Cargo.PRESIDENCIA, "0101", 10L, 2),
                new VotosMunicipio(Cargo.PRESIDENCIA, "0102", 10L, 1),
                new VotosMunicipio(Cargo.PRESIDENCIA, "0901", null, 1),
                new VotosMunicipio(Cargo.ALCALDIA, "0101", 20L, 2)));

        assertThat(conteos).contains(
                new Conteo(Cargo.PRESIDENCIA, Nivel.NACIONAL, null, null, 10L, 3),
                new Conteo(Cargo.PRESIDENCIA, Nivel.NACIONAL, null, null, null, 1),
                new Conteo(Cargo.PRESIDENCIA, Nivel.DEPARTAMENTAL, "01", null, 10L, 3),
                new Conteo(Cargo.PRESIDENCIA, Nivel.DEPARTAMENTAL, "09", null, 10L, 0),
                new Conteo(Cargo.PRESIDENCIA, Nivel.MUNICIPAL, "01", "0102", 10L, 1),
                new Conteo(Cargo.ALCALDIA, Nivel.MUNICIPAL, "01", "0101", 20L, 2));
        assertThat(conteos).filteredOn(conteo -> conteo.cargo() == Cargo.ALCALDIA)
                .allMatch(conteo -> conteo.nivel() == Nivel.MUNICIPAL);
    }

    @Test
    void sinVotosIncluyeCandidaturasYBlancosEnCero() {
        List<Conteo> conteos = escrutar(List.of());

        // Presidencia: 6 ámbitos con una candidatura y los blancos. Alcaldía: 3 blancos y 1.
        assertThat(conteos).hasSize(16).allMatch(conteo -> conteo.votos() == 0);
    }

    @Test
    void cierraLaCopiaDeLaEleccion() {
        escrutar(List.of());

        verify(escenario.elecciones).actualizarEstado(argThat(EleccionReferencia::estaCerrada));
    }

    @Test
    void unaEleccionCerradaNoSeCuentaDosVeces() {
        escenario.eleccionEn(EstadoEleccion.CERRADA);

        ejecutar();

        verifyNoInteractions(resultados);
        verify(escenario.elecciones, never()).actualizarEstado(any());
    }

    @Test
    void sinLaEleccionFallaParaReintentar() {
        when(escenario.elecciones.bloquear(1)).thenReturn(Optional.empty());

        EscenarioVotacion.fallaCon("eleccion-no-encontrada", this::ejecutar);
    }

    private List<Conteo> escrutar(List<VotosMunicipio> votos) {
        when(escenario.papeletas.contarSelecciones(1)).thenReturn(votos);
        ejecutar();
        verify(resultados).guardarEscrutinio(
                eq(Publicacion.escrutada(1, CIERRE)),
                guardados.capture());
        return guardados.getValue();
    }

    private void ejecutar() {
        new EscrutarEleccionUseCase(
                escenario.elecciones,
                escenario.padron,
                escenario.candidaturas,
                escenario.papeletas,
                resultados,
                Clock.fixed(CIERRE, ZoneOffset.UTC))
                .ejecutar(new EscrutarEleccionCommand(1));
    }

    private static CandidaturaReferencia candidatura(long id, Cargo cargo, String municipio) {
        return new CandidaturaReferencia(id, cargo, municipio, "Nombre", "Partido", "PAR", 3);
    }
}
