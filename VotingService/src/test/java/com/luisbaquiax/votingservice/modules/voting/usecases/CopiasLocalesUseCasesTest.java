package com.luisbaquiax.votingservice.modules.voting.usecases;

import com.luisbaquiax.votingservice.modules.voting.application.port.out.IMunicipioRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.models.CandidaturaReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Cargo;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EleccionReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoEleccion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Municipio;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Votante;
import com.luisbaquiax.votingservice.modules.voting.usecases.abrireleccion.application.AbrirEleccionCommand;
import com.luisbaquiax.votingservice.modules.voting.usecases.abrireleccion.application.AbrirEleccionUseCase;
import com.luisbaquiax.votingservice.modules.voting.usecases.registrareleccion.application.RegistrarEleccionCommand;
import com.luisbaquiax.votingservice.modules.voting.usecases.registrareleccion.application.RegistrarEleccionUseCase;
import com.luisbaquiax.votingservice.modules.voting.usecases.registrarvotante.application.RegistrarVotanteCommand;
import com.luisbaquiax.votingservice.modules.voting.usecases.registrarvotante.application.RegistrarVotanteUseCase;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.CIERRE;
import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.CUI;
import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.fallaCon;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Los casos de uso que alimentan las copias locales desde los eventos. */
class CopiasLocalesUseCasesTest {

    private final EscenarioVotacion escenario = new EscenarioVotacion();

    @Test
    void registraLaEleccionConSuPapeletaYSusMunicipios() {
        IMunicipioRepository municipios = mock(IMunicipioRepository.class);
        List<CandidaturaReferencia> papeleta = List.of(new CandidaturaReferencia(
                9, Cargo.PRESIDENCIA, null, "Nombre", "Partido", "PAR", 3));
        List<Municipio> conCentros = List.of(new Municipio("0101", "Mixco", "01", "Guatemala"));

        new RegistrarEleccionUseCase(escenario.elecciones, escenario.candidaturas, municipios)
                .ejecutar(new RegistrarEleccionCommand(
                        1, "E-1", "Elección", CIERRE.minusSeconds(60), CIERRE,
                        papeleta, conCentros));

        verify(escenario.elecciones).registrar(EleccionReferencia.programada(
                1, "E-1", "Elección", CIERRE.minusSeconds(60), CIERRE));
        verify(escenario.candidaturas).registrar(1, papeleta);
        verify(municipios).registrar(1, conCentros);
    }

    @Test
    void registraAlVotante() {
        new RegistrarVotanteUseCase(escenario.padron)
                .ejecutar(new RegistrarVotanteCommand(1, CUI, "0101", 8));

        verify(escenario.padron).registrar(1, new Votante(CUI, "0101", 8));
    }

    @Test
    void abreLaEleccionYFallaSiAunNoLlego() {
        escenario.eleccionEn(EstadoEleccion.PROGRAMADA);
        AbrirEleccionUseCase abrir = new AbrirEleccionUseCase(escenario.elecciones);

        abrir.ejecutar(new AbrirEleccionCommand(1));

        verify(escenario.elecciones).actualizarEstado(
                argThat(eleccion -> eleccion.estado() == EstadoEleccion.ABIERTA));
        when(escenario.elecciones.bloquear(1)).thenReturn(Optional.empty());
        fallaCon("eleccion-no-encontrada", () -> abrir.ejecutar(new AbrirEleccionCommand(1)));
    }
}
