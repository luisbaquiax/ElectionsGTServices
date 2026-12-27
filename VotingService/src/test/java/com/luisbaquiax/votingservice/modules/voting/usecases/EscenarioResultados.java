package com.luisbaquiax.votingservice.modules.voting.usecases;

import com.luisbaquiax.votingservice.modules.voting.application.port.out.FiltroResultados;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IResultadoRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.models.CandidaturaReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Cargo;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Conteo;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EmpadronadosMunicipio;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Nivel;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Publicacion;
import com.luisbaquiax.votingservice.modules.voting.usecases.helpers.LectorResultados;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.luisbaquiax.votingservice.modules.voting.usecases.EscenarioVotacion.CIERRE;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Elección 1 escrutada sin publicar: 3 papeletas en 0101, una candidatura presidencial y un
 * voto en blanco en los niveles nacional y departamental.
 */
public class EscenarioResultados extends EscenarioVotacion {

    public static final FiltroResultados TODOS = FiltroResultados.todos();

    public final IResultadoRepository resultados = mock(IResultadoRepository.class);
    public final LectorResultados lector = new LectorResultados(buscador, candidaturas, resultados);

    public EscenarioResultados() {
        estado(EstadoPublicacion.SIN_PUBLICAR);
        when(candidaturas.listarAprobadas(1)).thenReturn(List.of(
                new CandidaturaReferencia(
                        10, Cargo.PRESIDENCIA, null, "Nombre", "Partido", "PAR", 3)));
        when(padron.contarPorMunicipio(1)).thenReturn(List.of(
                new EmpadronadosMunicipio("01", "0101", 3),
                new EmpadronadosMunicipio("01", "0102", 2),
                new EmpadronadosMunicipio("09", "0901", 1)));
        when(papeletas.contarPorMunicipio(1)).thenReturn(Map.of("0101", 3L));
        when(participaciones.contar(1)).thenReturn(3L);
        when(resultados.listar(1, TODOS)).thenReturn(List.of(
                conteo(Nivel.NACIONAL, null, null, 10L, 2),
                conteo(Nivel.NACIONAL, null, null, null, 1),
                conteo(Nivel.DEPARTAMENTAL, "01", null, 10L, 2),
                conteo(Nivel.DEPARTAMENTAL, "01", null, null, 1),
                conteo(Nivel.MUNICIPAL, "01", "0102", 10L, 0),
                conteo(Nivel.MUNICIPAL, "01", "0102", null, 0)));
    }

    public void estado(EstadoPublicacion estado) {
        Optional<Publicacion> publicacion = Optional.of(
                new Publicacion(1, estado, CIERRE, CIERRE, CIERRE));
        when(resultados.buscar(1)).thenReturn(publicacion);
        when(resultados.bloquear(1)).thenReturn(publicacion);
    }

    public static Conteo conteo(
            Nivel nivel,
            String departamento,
            String municipio,
            Long candidatura,
            long votos) {

        return new Conteo(
                Cargo.PRESIDENCIA, nivel, departamento, municipio, candidatura, votos);
    }
}
