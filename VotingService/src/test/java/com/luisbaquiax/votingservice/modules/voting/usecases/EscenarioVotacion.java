package com.luisbaquiax.votingservice.modules.voting.usecases;

import com.luisbaquiax.votingservice.modules.shared.Cui;
import com.luisbaquiax.votingservice.modules.shared.application.api.errors.ElectionsException;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IEleccionRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IPadronRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IPapeletaRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IParticipacionRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.models.CandidaturaReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Cargo;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EleccionReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoEleccion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Votante;
import com.luisbaquiax.votingservice.modules.voting.usecases.helpers.BuscadorEleccion;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Elección 1 ABIERTA; el ciudadano vota en 0101 por las candidaturas 10 y 20. */
public class EscenarioVotacion {

    public static final Cui CUI = new Cui("1000000000101");
    public static final Instant CIERRE = Instant.parse("2027-06-28T00:00:00Z");
    public static final long PRESIDENCIAL = 10;
    public static final long ALCALDE = 20;

    public final IEleccionRepository elecciones = mock(IEleccionRepository.class);
    public final IPadronRepository padron = mock(IPadronRepository.class);
    public final ICandidaturaRepository candidaturas = mock(ICandidaturaRepository.class);
    public final IParticipacionRepository participaciones = mock(IParticipacionRepository.class);
    public final IPapeletaRepository papeletas = mock(IPapeletaRepository.class);
    public final BuscadorEleccion buscador = new BuscadorEleccion(elecciones);

    public EscenarioVotacion() {
        eleccionEn(EstadoEleccion.ABIERTA);
        when(padron.buscar(1, CUI)).thenReturn(Optional.of(
                new Votante(CUI, "0101", 8)));
        when(candidaturas.listarPapeleta(1, "0101")).thenReturn(List.of(
                candidatura(PRESIDENCIAL, Cargo.PRESIDENCIA, null),
                candidatura(ALCALDE, Cargo.ALCALDIA, "0101")));
        when(participaciones.registrar(any())).thenReturn(true);
    }

    public void eleccionEn(EstadoEleccion estado) {
        EleccionReferencia eleccion = new EleccionReferencia(
                1, "E-1", "Elección", estado, CIERRE.minusSeconds(39600), CIERRE);
        when(elecciones.bloquearCompartida("E-1")).thenReturn(Optional.of(eleccion));
        when(elecciones.bloquear(1)).thenReturn(Optional.of(eleccion));
        when(elecciones.buscar("E-1")).thenReturn(Optional.of(eleccion));
    }

    public static void fallaCon(String codigo, ThrowingCallable operacion) {
        assertThatExceptionOfType(ElectionsException.class)
                .isThrownBy(operacion)
                .returns(codigo, ElectionsException::getCode);
    }

    private static CandidaturaReferencia candidatura(long id, Cargo cargo, String municipio) {
        return new CandidaturaReferencia(id, cargo, municipio, "Nombre", "Partido", "PAR", 3);
    }
}
