package com.luisbaquiax.votingservice.modules.voting.usecases.verificarresultados.application;

import com.luisbaquiax.votingservice.modules.voting.application.port.out.FiltroResultados;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IPadronRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IPapeletaRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IParticipacionRepository;
import com.luisbaquiax.votingservice.modules.voting.application.port.out.IResultadoRepository;
import com.luisbaquiax.votingservice.modules.voting.domain.exceptions.ScrutinyNotAvailableException;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Conteo;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EleccionReferencia;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EmpadronadosMunicipio;
import com.luisbaquiax.votingservice.modules.voting.domain.models.Publicacion;
import com.luisbaquiax.votingservice.modules.voting.domain.models.TotalAmbito;
import com.luisbaquiax.votingservice.modules.voting.usecases.helpers.BuscadorEleccion;
import com.luisbaquiax.votingservice.modules.voting.usecases.helpers.Paginacion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Vuelve a contar las papeletas y las compara con el escrutinio guardado. */
@Service
@RequiredArgsConstructor
public class VerificarResultadosUseCase {

    private final BuscadorEleccion elecciones;
    private final IPadronRepository padron;
    private final IParticipacionRepository participaciones;
    private final IPapeletaRepository papeletas;
    private final IResultadoRepository resultados;

    @Transactional(readOnly = true)
    public VerificarResultadosResult ejecutar(VerificarResultadosQuery query) {
        EleccionReferencia eleccion = elecciones.buscar(query.eleccion());
        Publicacion publicacion = resultados.buscar(eleccion.id())
                .orElseThrow(ScrutinyNotAvailableException::new);
        Map<String, Long> aceptadas = papeletas.contarPorMunicipio(eleccion.id());
        long total = aceptadas.values().stream().mapToLong(Long::longValue).sum();
        long votantes = participaciones.contar(eleccion.id());
        List<TotalAmbito> ambitos = comparar(
                resultados.listar(eleccion.id(), FiltroResultados.todos()),
                padron.contarPorMunicipio(eleccion.id()),
                aceptadas);
        return new VerificarResultadosResult(
                publicacion.estado(),
                votantes,
                total,
                votantes == total && ambitos.stream().allMatch(TotalAmbito::coincide),
                Paginacion.cortar(ambitos, query.pagina()));
    }

    private static List<TotalAmbito> comparar(
            List<Conteo> conteos,
            List<EmpadronadosMunicipio> municipios,
            Map<String, Long> aceptadas) {

        // La clave es el ámbito con sus papeletas y sin votos.
        Map<TotalAmbito, Long> votos = new LinkedHashMap<>();
        for (Conteo conteo : conteos)
            votos.merge(
                    new TotalAmbito(
                            conteo.cargo(),
                            conteo.nivel(),
                            conteo.departamento(),
                            conteo.municipio(),
                            papeletasDe(conteo, municipios, aceptadas),
                            0),
                    conteo.votos(),
                    Long::sum);
        return votos.entrySet().stream()
                .map(entrada -> conVotos(entrada.getKey(), entrada.getValue()))
                .toList();
    }

    private static long papeletasDe(
            Conteo conteo,
            List<EmpadronadosMunicipio> municipios,
            Map<String, Long> aceptadas) {

        return municipios.stream()
                .filter(fila -> conteo.departamento() == null
                        || conteo.departamento().equals(fila.departamento()))
                .filter(fila -> conteo.municipio() == null
                        || conteo.municipio().equals(fila.municipio()))
                .mapToLong(fila -> aceptadas.getOrDefault(fila.municipio(), 0L))
                .sum();
    }

    private static TotalAmbito conVotos(TotalAmbito ambito, long votos) {
        return new TotalAmbito(
                ambito.cargo(),
                ambito.nivel(),
                ambito.departamento(),
                ambito.municipio(),
                ambito.papeletas(),
                votos);
    }
}
